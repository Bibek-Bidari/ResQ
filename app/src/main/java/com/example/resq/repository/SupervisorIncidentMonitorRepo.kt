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
}
