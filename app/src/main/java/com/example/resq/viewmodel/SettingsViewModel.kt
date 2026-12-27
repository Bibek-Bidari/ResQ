package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.SettingsModel
import com.example.resq.repository.SettingsRepo
import com.example.resq.repository.SettingsRepoImpl

class SettingsViewModel(
    private val repository: SettingsRepo = SettingsRepoImpl()
) : ViewModel() {

    fun getUserSettings(
        callback: (Boolean, SettingsModel, String) -> Unit,
    ) {
        repository.getUserSettings(callback)
    }

    fun updatePassword(
        currentPassword: String,
        newPassword: String,
        callback: (Boolean, String) -> Unit,
    ) {
        repository.updatePassword(currentPassword, newPassword, callback)
    }

    fun signOut(
        callback: (Boolean, String) -> Unit,
    ) {
        repository.signOut(callback)
    }
}
