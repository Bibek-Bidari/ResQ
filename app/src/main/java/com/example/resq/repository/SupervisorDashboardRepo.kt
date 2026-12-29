package com.example.resq.repository

import com.example.resq.model.SupervisorDashboardModel

interface SupervisorDashboardRepo {
    fun getSupervisorDashboardData(
        supervisorNameHint: String? = null,
        callback: (Boolean, SupervisorDashboardModel, String) -> Unit
    )
}
