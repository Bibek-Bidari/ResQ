package com.example.resq.repository

import com.example.resq.model.ResqUiStateStore
import com.example.resq.model.SupervisorIncidentMonitorModel

class SupervisorIncidentMonitorRepoImpl : SupervisorIncidentMonitorRepo {
    override fun getIncidents(callback: (Boolean, SupervisorIncidentMonitorModel, String) -> Unit) {
        val list = ResqUiStateStore.supervisorIncidents.toList()
        callback(
            true,
            SupervisorIncidentMonitorModel(
                incidents = list,
                activeCount = list.count { it.isActive },
                resolvedCount = list.count { !it.isActive }
            ),
            "Incidents loaded"
        )
    }

    override fun escalateIncident(incidentId: String, callback: (Boolean, String) -> Unit) {
        val list = ResqUiStateStore.supervisorIncidents
        val idx = list.indexOfFirst { it.incidentId == incidentId }
        if (idx >= 0) {
            val curr = list[idx]
            list[idx] = curr.copy(
                priority = "HIGH",
                timelineEvents = curr.timelineEvents + ("Now" to "Supervisor Escalated Response")
            )
            callback(true, "Escalated $incidentId")
        } else {
            callback(false, "Incident not found")
        }
    }
}
