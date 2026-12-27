package com.example.resq.model

data class ResqCreateAccountModel(
    var id: String = "",
    val role: String = "Citizen",
    val fullName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val password: String = "",
    val agreedToTerms: Boolean = true
)
