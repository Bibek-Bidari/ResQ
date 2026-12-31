package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.SupervisorIncidentMonitorModel
import com.example.resq.repository.SupervisorIncidentMonitorRepo
import com.example.resq.repository.SupervisorIncidentMonitorRepoImpl

class SupervisorIncidentMonitorViewModel(
    private val repository: SupervisorIncidentMonitorRepo = SupervisorIncidentMonitorRepoImpl()
) : ViewModel() {

    fun getIncidents(
        callback: (Boolean, SupervisorIncidentMonitorModel, String) -> Unit
    ) {
        repository.getIncidents(callback)
    }

    fun escalateIncident(
        incidentId: String,
        callback: (Boolean, String) -> Unit
    ) {
        repository.escalateIncident(incidentId, callback)
    }
}
