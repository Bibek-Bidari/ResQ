package com.example.resq.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.resq.R
import com.example.resq.model.ResqNotificationItem
import com.example.resq.model.ResqUiStateStore
import com.example.resq.repository.NotificationsRepoImpl
import com.example.resq.utils.NotificationDeepLinkHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Handles incoming FCM push alerts and token refreshes (S6-T07, S6-T08).
 */
class ResqFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val uid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull().orEmpty()
        if (uid.isNotBlank()) {
            NotificationsRepoImpl().registerFcmToken(uid, token) { _, _ -> }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "ResQ Emergency Alert"
        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: "Tap to open ResQ alert details."
        val category = remoteMessage.data["category"] ?: "EMERGENCY DISPATCH"
        val targetScreen = remoteMessage.data["targetScreen"] ?: "NOTIFICATIONS"
        val incidentId = remoteMessage.data["incidentId"].orEmpty()
        val notifId = "FCM-${System.currentTimeMillis()}"

        ResqUiStateStore.notifications.add(
            0,
            ResqNotificationItem(
                id = notifId,
                category = category,
                title = title,
                body = body,
                timeAgo = "Just now",
                isUnread = true,
                isEmergency = category == "EMERGENCY DISPATCH" || category == "STATUS UPDATE",
                targetScreen = targetScreen,
                incidentId = incidentId,
                deliveryStatus = "DELIVERED"
            )
        )

        NotificationDeepLinkHelper.recordDeliveryStatus(
            notificationId = notifId,
            delivered = true,
            detail = "Received via FCM for $targetScreen"
        )

        showLocalNotification(notifId, title, body, targetScreen, incidentId)
    }

    private fun showLocalNotification(
        notificationId: String,
        title: String,
        body: String,
        targetScreen: String,
        incidentId: String
    ) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "resq_emergency_alerts"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "ResQ Emergency Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val pendingIntent = NotificationDeepLinkHelper.buildDeepLinkPendingIntent(
            context = applicationContext,
            targetScreen = targetScreen,
            incidentId = incidentId
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        manager.notify(notificationId.hashCode(), notification)
    }
}
