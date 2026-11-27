package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.ResetPasswordModel
import com.example.resq.repository.ResetPasswordRepo
import com.example.resq.repository.ResetPasswordRepoImpl

class ResetPasswordViewModel(
    private val repository: ResetPasswordRepo = ResetPasswordRepoImpl()
) : ViewModel() {

    fun resetPassword(
        model: ResetPasswordModel,
        callback: (Boolean, String) -> Unit,
    ) {
        if (model.otpCode.length < 6) {
            callback(false, "Please enter the complete 6-digit verification code")
            return
        }

        if (model.newPassword.isBlank() || model.confirmPassword.isBlank()) {
            callback(false, "Please enter and confirm your new password")
            return
        }

        if (model.newPassword != model.confirmPassword) {
            callback(false, "Passwords do not match")
            return
        }

        repository.resetPassword(model, callback)
    }

    fun resendCode(
        email: String,
        callback: (Boolean, String) -> Unit,
    ) {
        repository.resendCode(email, callback)
    }
}
