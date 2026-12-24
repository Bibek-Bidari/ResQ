package com.example.resq.repository

import com.example.resq.model.ResqNotificationItem
import com.example.resq.model.ResqUiStateStore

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
 * Builds dispatch-triggered assignment alert payloads (S6-T10).
 */
object DispatchAlertManager {

    fun dispatchAssignmentAlert(
        incidentId: String,
        officerUid: String,
        incidentTitle: String,
        location: String,
        ackTimeoutSeconds: Int = 45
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
        return payload
    }
}
