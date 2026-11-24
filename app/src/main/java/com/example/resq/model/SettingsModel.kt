package com.example.resq.model

data class SettingsModel(
    val userName: String = "Aarav Shrestha",
    val phoneAndLocation: String = "+977-9841234567 · Kathmandu",
    val isVerified: Boolean = true,
    val isLiveGpsSharingEnabled: Boolean = true,
    val isEmergencyTrafficAlertsEnabled: Boolean = true,
    val emergencyContactCount: Int = 2,
    val selectedLanguage: String = "English"
)
