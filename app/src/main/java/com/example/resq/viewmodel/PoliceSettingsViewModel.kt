package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.PoliceSettingsModel
import com.example.resq.repository.PoliceSettingsRepo
import com.example.resq.repository.PoliceSettingsRepoImpl

class PoliceSettingsViewModel(
    private val repository: PoliceSettingsRepo = PoliceSettingsRepoImpl()
) : ViewModel() {

    fun getSettings(callback: (Boolean, PoliceSettingsModel, String) -> Unit) {
        repository.getSettings(callback)
    }

    fun updateProfile(fullName: String, phone: String, callback: (Boolean, String) -> Unit) {
        repository.updateProfile(fullName, phone, callback)
    }

    fun updatePassword(currentPassword: String, newPassword: String, callback: (Boolean, String) -> Unit) {
        repository.updatePassword(currentPassword, newPassword, callback)
    }

    fun signOut(callback: (Boolean, String) -> Unit) {
        repository.signOut(callback)
    }
}
