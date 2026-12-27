package com.example.resq.repository

import com.example.resq.model.NotificationsModel

interface NotificationsRepo {
    fun getNotifications(callback: (Boolean, NotificationsModel, String) -> Unit)
    fun markAsRead(notificationId: String, callback: (Boolean, String) -> Unit)
    fun markAllAsRead(callback: (Boolean, String) -> Unit)

    fun registerFcmToken(
        uid: String,
        token: String,
        callback: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        callback(true, "FCM token synced")
    }

    fun sendCitizenStatusNotification(
        citizenUid: String,
        incidentId: String,
        newStatus: String,
        message: String,
        callback: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        callback(true, "Status notification queued")
    }
}
