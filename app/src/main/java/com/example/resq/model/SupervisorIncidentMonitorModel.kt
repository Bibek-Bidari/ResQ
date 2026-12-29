package com.example.resq.model

data class SupervisorIncidentMonitorModel(
    val incidents: List<SupervisorIncidentItem> = emptyList(),
    val activeCount: Int = 0,
    val resolvedCount: Int = 0
)
