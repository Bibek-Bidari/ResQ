package com.example.resq.utils

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.resq.model.PoliceAssignmentItem
import com.example.resq.model.ResqNotificationItem
import com.example.resq.model.ResqUiStateStore
import com.example.resq.view.NotificationsActivity
import com.example.resq.view.PoliceIncidentDetailActivity
import com.example.resq.view.TrackReportActivity
import java.util.concurrent.ConcurrentHashMap

data class AlertDeliveryLog(
    val notificationId: String,
    val delivered: Boolean,
    val detail: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

/**
 * Resolves deep links from FCM / Notifications inbox and syncs pending officer assignment
 * alerts with delivery audit logs without falsely marking dispatches as accepted (S6-T08).
 */
object NotificationDeepLinkHelper {
    val deliveryLogs = ConcurrentHashMap<String, AlertDeliveryLog>()

    fun buildNotificationIntent(
        context: Context,
        targetScreen: String,
        incidentId: String = ""
    ): Intent {
        return when (targetScreen.uppercase()) {
            "POLICE_INCIDENT_DETAIL" -> Intent(context, PoliceIncidentDetailActivity::class.java).apply {
                putExtra("ASSIGNMENT_ID", incidentId)
            }
            "TRACK_REPORT" -> Intent(context, TrackReportActivity::class.java).apply {
                putExtra("REPORT_ID", incidentId)
            }
            else -> Intent(context, NotificationsActivity::class.java).apply {
                putExtra("INCIDENT_ID", incidentId)
            }
        }
    }

    fun buildDeepLinkPendingIntent(
        context: Context,
        targetScreen: String,
        incidentId: String = ""
    ): PendingIntent {
        val intent = buildNotificationIntent(context, targetScreen, incidentId).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            (targetScreen + incidentId).hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun syncPendingAssignmentAlerts(
        assignments: List<PoliceAssignmentItem> = ResqUiStateStore.policeAssignments,
        callback: (Int, List<AlertDeliveryLog>) -> Unit
    ) {
        val pending = assignments.filter { it.status == "PENDING" }
        pending.forEach { item ->
            val alertId = "SYNC-${item.assignmentId}"
            val exists = ResqUiStateStore.notifications.any {
                it.incidentId == item.assignmentId && it.category == "EMERGENCY DISPATCH"
            }
            if (!exists) {
                ResqUiStateStore.notifications.add(
                    0,
                    ResqNotificationItem(
                        id = alertId,
                        category = "EMERGENCY DISPATCH",
                        title = "Pending Dispatch — ${item.assignmentId}",
                        body = "${item.title} (${item.location}). Pending officer acknowledgment.",
                        timeAgo = item.timeAgo,
                        isUnread = true,
                        isEmergency = true,
                        targetScreen = "POLICE_INCIDENT_DETAIL",
                        incidentId = item.assignmentId,
                        deliveryStatus = "PENDING_ACK"
                    )
                )
            }
            recordDeliveryStatus(alertId, delivered = true, detail = "Pending alert synced cleanly")
        }
        callback(pending.size, deliveryLogs.values.toList())
    }

    fun recordDeliveryStatus(notificationId: String, delivered: Boolean, detail: String) {
        deliveryLogs[notificationId] = AlertDeliveryLog(
            notificationId = notificationId,
            delivered = delivered,
            detail = detail
        )
    }
}
