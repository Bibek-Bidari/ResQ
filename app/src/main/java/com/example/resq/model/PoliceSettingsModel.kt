package com.example.resq.model

data class PoliceSettingsModel(
    val fullName: String = "SI Bikram Thapa",
    val badgeId: String = "NP-2041",
    val email: String = "bikram.thapa@nepalpolice.gov.np",
    val phone: String = "+977-9841-998877",
    val station: String = "Metropolitan Police Circle, Thamel",
    val unit: String = "Ktm-04 Quick Response Team",
    val isVerified: Boolean = true,
    val dispatchSoundAlerts: Boolean = true
)
