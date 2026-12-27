package com.example.resq.repository

import android.os.Handler
import android.os.Looper
import com.example.resq.model.ResqNotificationItem
import com.example.resq.model.ResqUiStateStore
import java.util.concurrent.ConcurrentHashMap

data class DispatchAlertPayload(
    val alertId: String,
    val incidentId: String,
    val officerUid: String,
    val title: String,
    val body: String,
    val ackTimeoutSeconds: Int,
    val createdAtMillis: Long = System.currentTimeMillis()
)

/**
 * Manages dispatch-triggered assignment alert payloads and ACK expiry timers (S6-T10).
 */
object DispatchAlertManager {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val activeTimers = ConcurrentHashMap<String, Runnable>()

    fun dispatchAssignmentAlert(
        incidentId: String,
        officerUid: String,
        incidentTitle: String,
        location: String,
        ackTimeoutSeconds: Int = 45,
        onAckTimeout: (DispatchAlertPayload) -> Unit = {}
    ): DispatchAlertPayload {
        val alertId = "ALT-${System.currentTimeMillis()}"
        val payload = DispatchAlertPayload(
            alertId = alertId,
            incidentId = incidentId,
            officerUid = officerUid,
            title = "Emergency Dispatch — $incidentId",
            body = "$incidentTitle at $location. Acknowledge within ${ackTimeoutSeconds}s.",
            ackTimeoutSeconds = ackTimeoutSeconds
        )

        ResqUiStateStore.notifications.add(
            0,
            ResqNotificationItem(
                id = alertId,
                category = "EMERGENCY DISPATCH",
                title = payload.title,
                body = payload.body,
                timeAgo = "Just now",
                isUnread = true,
                isEmergency = true,
                targetScreen = "POLICE_INCIDENT_DETAIL",
                incidentId = incidentId,
                deliveryStatus = "SENT"
            )
        )

        cancelAckTimer(incidentId)
        val timeoutRunnable = Runnable {
            activeTimers.remove(incidentId)
            onAckTimeout(payload)
        }
        activeTimers[incidentId] = timeoutRunnable
        mainHandler.postDelayed(timeoutRunnable, ackTimeoutSeconds * 1000L)
        return payload
    }

    fun acknowledgeAlert(incidentId: String) {
        cancelAckTimer(incidentId)
    }

    fun cancelAckTimer(incidentId: String) {
        activeTimers.remove(incidentId)?.let { mainHandler.removeCallbacks(it) }
    }
}
