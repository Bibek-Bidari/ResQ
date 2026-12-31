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

    fun assignSupportingOfficer(
        incidentId: String,
        officerName: String,
        officerBadge: String = "",
        callback: (Boolean, String) -> Unit
    ) {
        repository.assignSupportingOfficer(incidentId, officerName, officerBadge, callback)
    }

    fun reassignPrimaryOfficer(
        incidentId: String,
        newOfficerName: String,
        newOfficerBadge: String,
        reason: String,
        callback: (Boolean, String) -> Unit
    ) {
        repository.reassignPrimaryOfficer(incidentId, newOfficerName, newOfficerBadge, reason, callback)
    }

    fun evaluateSlaBreaches(
        slaLimitMinutes: Long = 10L,
        nowMillis: Long = System.currentTimeMillis()
    ): List<String> = repository.evaluateSlaBreaches(slaLimitMinutes, nowMillis)
}
