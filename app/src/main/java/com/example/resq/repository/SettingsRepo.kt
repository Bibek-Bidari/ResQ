package com.example.resq.repository

import com.example.resq.model.SettingsModel

interface SettingsRepo {
    fun getUserSettings(
        callback: (Boolean, SettingsModel, String) -> Unit,
    )

    fun updatePassword(
        currentPassword: String,
        newPassword: String,
        callback: (Boolean, String) -> Unit,
    )

    fun signOut(
        callback: (Boolean, String) -> Unit,
    )
}
