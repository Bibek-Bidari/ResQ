package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.DashboardModel
import com.example.resq.repository.DashboardRepo
import com.example.resq.repository.DashboardRepoImpl

class DashboardViewModel(
    private val repository: DashboardRepo = DashboardRepoImpl()
) : ViewModel() {

    fun getDashboardData(
        callback: (Boolean, DashboardModel, String) -> Unit,
    ) {
        repository.getDashboardData(callback)
    }

    fun observeDashboardData(
        roleHint: String? = null,
        callback: (Boolean, DashboardModel, String) -> Unit,
    ) {
        repository.observeDashboardData(roleHint, callback)
    }

    fun signOut() {
        repository.signOut()
    }

    override fun onCleared() {
        super.onCleared()
        repository.clearListeners()
    }
}
