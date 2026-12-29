package com.example.resq.repository

import com.example.resq.model.SupervisorSettingsModel

interface SupervisorSettingsRepo {
    fun getSettings(callback: (Boolean, SupervisorSettingsModel, String) -> Unit)
    fun updateProfile(fullName: String, phone: String, callback: (Boolean, String) -> Unit)
    fun updatePassword(currentPassword: String, newPassword: String, callback: (Boolean, String) -> Unit)
    fun signOut(callback: (Boolean, String) -> Unit)
}
