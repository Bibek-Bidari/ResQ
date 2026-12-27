package com.example.resq.repository

import com.example.resq.model.DashboardModel

interface DashboardRepo {
    fun getDashboardData(
        callback: (Boolean, DashboardModel, String) -> Unit,
    )

    fun observeDashboardData(
        roleHint: String? = null,
        callback: (Boolean, DashboardModel, String) -> Unit,
    )

    fun clearListeners()

    fun signOut()
}
