package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.PoliceDashboardModel
import com.example.resq.repository.PoliceDashboardRepo
import com.example.resq.repository.PoliceDashboardRepoImpl

class PoliceDashboardViewModel(
    private val repository: PoliceDashboardRepo = PoliceDashboardRepoImpl()
) : ViewModel() {

    fun getPoliceDashboardData(
        officerNameHint: String? = null,
        callback: (Boolean, PoliceDashboardModel, String) -> Unit
    ) {
        repository.getPoliceDashboardData(officerNameHint, callback)
    }

    fun setOnDutyStatus(onDuty: Boolean, callback: (Boolean, String) -> Unit) {
        repository.setOnDutyStatus(onDuty, callback)
    }

    fun acceptIncomingAssignment(assignmentId: String, callback: (Boolean, String) -> Unit) {
        repository.acceptIncomingAssignment(assignmentId, callback)
    }

    fun declineIncomingAssignment(assignmentId: String, callback: (Boolean, String) -> Unit) {
        repository.declineIncomingAssignment(assignmentId, callback)
    }
}
