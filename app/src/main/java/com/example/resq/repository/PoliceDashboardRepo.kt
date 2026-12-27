package com.example.resq.repository

import com.example.resq.model.PoliceDashboardModel

interface PoliceDashboardRepo {
    fun getPoliceDashboardData(
        officerNameHint: String? = null,
        callback: (Boolean, PoliceDashboardModel, String) -> Unit
    )

    fun setOnDutyStatus(
        onDuty: Boolean,
        callback: (Boolean, String) -> Unit
    )

    fun acceptIncomingAssignment(
        assignmentId: String,
        callback: (Boolean, String) -> Unit
    )

    fun declineIncomingAssignment(
        assignmentId: String,
        callback: (Boolean, String) -> Unit
    )
}
