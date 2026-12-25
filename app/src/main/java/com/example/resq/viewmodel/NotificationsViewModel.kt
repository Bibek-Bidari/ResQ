package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.NotificationsModel
import com.example.resq.repository.NotificationsRepo
import com.example.resq.repository.NotificationsRepoImpl

class NotificationsViewModel(
    private val repository: NotificationsRepo = NotificationsRepoImpl()
) : ViewModel() {

    fun getNotifications(callback: (Boolean, NotificationsModel, String) -> Unit) {
        repository.getNotifications(callback)
    }

    fun markAsRead(notificationId: String, callback: (Boolean, String) -> Unit) {
        repository.markAsRead(notificationId, callback)
    }

    fun markAllAsRead(callback: (Boolean, String) -> Unit) {
        repository.markAllAsRead(callback)
    }

    fun registerFcmToken(uid: String, token: String, callback: (Boolean, String) -> Unit = { _, _ -> }) {
        repository.registerFcmToken(uid, token, callback)
    }
}
