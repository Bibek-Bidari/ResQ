package com.example.resq.repository

import com.example.resq.model.NotificationsModel
import com.example.resq.model.ResqNotificationItem
import com.example.resq.model.ResqUiStateStore
import com.google.firebase.database.FirebaseDatabase

class NotificationsRepoImpl : NotificationsRepo {
    override fun getNotifications(callback: (Boolean, NotificationsModel, String) -> Unit) {
        val list = ResqUiStateStore.notifications.toList()
        callback(
            true,
            NotificationsModel(
                notifications = list,
                unreadCount = list.count { it.isUnread },
                emergencyCount = list.count { it.isEmergency },
                syncStatus = "SYNCED"
            ),
            "Notifications loaded"
        )
    }

    override fun markAsRead(notificationId: String, callback: (Boolean, String) -> Unit) {
        val list = ResqUiStateStore.notifications
        val idx = list.indexOfFirst { it.id == notificationId }
        if (idx >= 0 && list[idx].isUnread) {
            list[idx] = list[idx].copy(isUnread = false)
        }
        callback(true, "Marked as read")
    }

    override fun markAllAsRead(callback: (Boolean, String) -> Unit) {
        val list = ResqUiStateStore.notifications
        list.forEachIndexed { index, item ->
            if (item.isUnread) {
                list[index] = item.copy(isUnread = false)
            }
        }
        callback(true, "All notifications marked as read")
    }

    override fun registerFcmToken(uid: String, token: String, callback: (Boolean, String) -> Unit) {
        if (uid.isBlank() || token.isBlank()) {
            callback(false, "Invalid UID or FCM token")
            return
        }
        runCatching {
            FirebaseDatabase.getInstance().reference
                .child("resq_users")
                .child(uid)
                .child("fcmToken")
                .setValue(token)
        }
        callback(true, "FCM token synced")
    }

    override fun sendCitizenStatusNotification(
        citizenUid: String,
        incidentId: String,
        newStatus: String,
        message: String,
        callback: (Boolean, String) -> Unit
    ) {
        val notifId = "ST-${System.currentTimeMillis()}"
        val item = ResqNotificationItem(
            id = notifId,
            category = "STATUS UPDATE",
            title = "Incident $incidentId — $newStatus",
            body = message,
            timeAgo = "Just now",
            isUnread = true,
            isEmergency = true,
            targetScreen = "TRACK_REPORT",
            incidentId = incidentId,
            deliveryStatus = "SENT"
        )
        ResqUiStateStore.notifications.add(0, item)

        runCatching {
            val payload = mapOf(
                "id" to notifId,
                "category" to item.category,
                "title" to item.title,
                "body" to item.body,
                "incidentId" to incidentId,
                "status" to newStatus,
                "targetScreen" to item.targetScreen,
                "timestamp" to System.currentTimeMillis(),
                "isUnread" to true
            )
            FirebaseDatabase.getInstance().reference
                .child("notifications")
                .child(citizenUid)
                .child(notifId)
                .setValue(payload)
        }
        callback(true, "Citizen status notification dispatched")
    }
}
