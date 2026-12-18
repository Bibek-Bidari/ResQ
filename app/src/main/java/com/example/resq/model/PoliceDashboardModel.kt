package com.example.resq.model

data class PoliceDashboardModel(
    val officerName: String = "SI Bikram Thapa",
    val badgeId: String = "NP-2041",
    val unitCode: String = "Unit Ktm-04",
    val onDuty: Boolean = true,
    val pendingAssignmentsCount: Int = 1,
    val activeResponseCount: Int = 1,
    val resolvedTodayCount: Int = 7,
    val avgEtaText: String = "4m",
    val incomingAssignment: PoliceAssignmentItem? = null,
    val activeAssignment: PoliceAssignmentItem? = null
)
