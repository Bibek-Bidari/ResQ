package com.example.resq.model

data class ResqLoginModel(
    val email: String = "",
    val password: String = "",
    val role: String = "Citizen",
    val rememberMe: Boolean = false
)
