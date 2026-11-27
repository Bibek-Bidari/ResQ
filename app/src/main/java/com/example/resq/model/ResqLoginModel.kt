package com.example.resq.model

data class ResqLoginModel(
    val email: String = "",
    val password: String = "",
    val role: String = "Citizen",
    val rememberMe: Boolean = false
)

data class ResqUserProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val role: String = "Citizen",
    val isVerified: Boolean = true
)
