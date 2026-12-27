package com.example.resq.repository

import com.example.resq.model.PoliceSettingsModel

interface PoliceSettingsRepo {
    fun getSettings(callback: (Boolean, PoliceSettingsModel, String) -> Unit)
    fun updateProfile(fullName: String, phone: String, callback: (Boolean, String) -> Unit)
    fun updatePassword(currentPassword: String, newPassword: String, callback: (Boolean, String) -> Unit)
    fun signOut(callback: (Boolean, String) -> Unit)
}
