package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.SupervisorSettingsModel
import com.example.resq.repository.SupervisorSettingsRepo
import com.example.resq.repository.SupervisorSettingsRepoImpl

class SupervisorSettingsViewModel(
    private val repository: SupervisorSettingsRepo = SupervisorSettingsRepoImpl()
) : ViewModel() {

    fun getSettings(callback: (Boolean, SupervisorSettingsModel, String) -> Unit) {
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
