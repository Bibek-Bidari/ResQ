package com.example.resq.model

data class ResetPasswordModel(
    val email: String = "",
    val otpCode: String = "",
    val newPassword: String = "",
    val confirmPassword: String = ""
)
