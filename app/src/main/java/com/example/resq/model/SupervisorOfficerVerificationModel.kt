package com.example.resq.model

data class SupervisorOfficerVerificationModel(
    val applications: List<SupervisorOfficerVerificationItem> = emptyList(),
    val pendingCount: Int = 6,
    val approvedCount: Int = 148,
    val rejectedCount: Int = 4
)
