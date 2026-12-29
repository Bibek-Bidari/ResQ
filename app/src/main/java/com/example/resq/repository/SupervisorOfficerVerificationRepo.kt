package com.example.resq.repository

import com.example.resq.model.SupervisorOfficerVerificationModel

interface SupervisorOfficerVerificationRepo {
    fun getApplications(
        callback: (Boolean, SupervisorOfficerVerificationModel, String) -> Unit
    )

    fun updateOfficerStatus(
        applicationId: String,
        newStatus: String,
        callback: (Boolean, String) -> Unit
    )
}
