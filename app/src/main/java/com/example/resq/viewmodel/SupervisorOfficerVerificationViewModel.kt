package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.SupervisorOfficerVerificationModel
import com.example.resq.repository.SupervisorOfficerVerificationRepo
import com.example.resq.repository.SupervisorOfficerVerificationRepoImpl

class SupervisorOfficerVerificationViewModel(
    private val repository: SupervisorOfficerVerificationRepo = SupervisorOfficerVerificationRepoImpl()
) : ViewModel() {

    fun getApplications(
        callback: (Boolean, SupervisorOfficerVerificationModel, String) -> Unit
    ) {
        repository.getApplications(callback)
    }

    fun updateOfficerStatus(
        applicationId: String,
        newStatus: String,
        callback: (Boolean, String) -> Unit
    ) {
        repository.updateOfficerStatus(applicationId, newStatus, callback)
    }
}
