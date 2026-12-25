package com.example.resq.model

data class NotificationsModel(
    val notifications: List<ResqNotificationItem> = emptyList(),
    val unreadCount: Int = 0,
    val emergencyCount: Int = 0,
    val fcmToken: String = "",
    val syncStatus: String = "READY"
)
