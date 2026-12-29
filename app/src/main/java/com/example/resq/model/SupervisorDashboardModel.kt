package com.example.resq.model

data class SupervisorDashboardModel(
    val supervisorName: String = "Bibek Adhikari",
    val stationTitle: String = "Kathmandu Metropolitan HQ",
    val activeEmergenciesCount: Int = 12,
    val pendingVerificationCount: Int = 6,
    val verifiedOfficersCount: Int = 148,
    val availableOfficersCount: Int = 42,
    val unreadNotificationsCount: Int = 2
)
