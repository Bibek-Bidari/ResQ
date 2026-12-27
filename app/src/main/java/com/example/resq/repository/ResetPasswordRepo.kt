package com.example.resq.repository

import com.example.resq.model.ResetPasswordModel

interface ResetPasswordRepo {
    fun resetPassword(
        model: ResetPasswordModel,
        callback: (Boolean, String) -> Unit,
    )

    fun resendCode(
        email: String,
        callback: (Boolean, String) -> Unit,
    )
}
