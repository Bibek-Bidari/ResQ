package com.example.resq.model

data class PoliceAssignmentsModel(
    val assignments: List<PoliceAssignmentItem> = emptyList(),
    val pendingCount: Int = 0,
    val activeCount: Int = 0,
    val doneCount: Int = 0
)
