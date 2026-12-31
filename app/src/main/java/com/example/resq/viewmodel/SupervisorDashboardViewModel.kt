package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.SupervisorDashboardModel
import com.example.resq.repository.SupervisorDashboardRepo
import com.example.resq.repository.SupervisorDashboardRepoImpl

class SupervisorDashboardViewModel(
    private val repository: SupervisorDashboardRepo = SupervisorDashboardRepoImpl()
) : ViewModel() {

    fun getSupervisorDashboardData(
        supervisorNameHint: String? = null,
        callback: (Boolean, SupervisorDashboardModel, String) -> Unit
    ) {
        repository.getSupervisorDashboardData(supervisorNameHint, callback)
    }
}
