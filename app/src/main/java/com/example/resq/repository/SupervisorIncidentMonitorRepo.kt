package com.example.resq.repository

import com.example.resq.model.SupervisorIncidentMonitorModel

interface SupervisorIncidentMonitorRepo {
    fun getIncidents(
        callback: (Boolean, SupervisorIncidentMonitorModel, String) -> Unit
    )

    fun escalateIncident(
        incidentId: String,
        callback: (Boolean, String) -> Unit
    )

    fun assignSupportingOfficer(
        incidentId: String,
        officerName: String,
        officerBadge: String = "",
        callback: (Boolean, String) -> Unit
    )

    fun reassignPrimaryOfficer(
        incidentId: String,
        newOfficerName: String,
        newOfficerBadge: String,
        reason: String,
        callback: (Boolean, String) -> Unit
    )

    fun evaluateSlaBreaches(
        slaLimitMinutes: Long = 10L,
        nowMillis: Long = System.currentTimeMillis()
    ): List<String>
}
