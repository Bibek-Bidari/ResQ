package com.example.resq.repository

import com.example.resq.model.ForgetPasswordModel

interface ForgetPasswordRepo {
    fun sendResetCode(
        model: ForgetPasswordModel,
        callback: (Boolean, String) -> Unit,
    )
}
