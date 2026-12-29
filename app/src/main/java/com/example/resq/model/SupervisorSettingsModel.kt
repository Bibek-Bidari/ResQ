package com.example.resq.model

data class SupervisorSettingsModel(
    val fullName: String = "Bibek Adhikari",
    val supervisorId: String = "SUP-NP-014",
    val email: String = "bibek.adhikari@resq.gov.np",
    val phone: String = "+977-98511-44210",
    val station: String = "Kathmandu Metropolitan HQ",
    val jurisdiction: String = "Kathmandu Valley",
    val isVerified: Boolean = true,
    val notificationsEnabled: Boolean = true
)
