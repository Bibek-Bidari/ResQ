package com.example.resq.model

data class PoliceRegistrationModel(
    var id: String = "",
    val fullName: String = "",
    val badgeId: String = "",
    val rank: String = "Sub-Inspector (SI)",
    val policeStation: String = "Kathmandu Metropolitan HQ",
    val phoneNumber: String = "",
    val email: String = "",
    val password: String = "",
    val policeIdPhotoUri: String = "",
    val agreedToTerms: Boolean = true,
    val isVerified: Boolean = false
)
