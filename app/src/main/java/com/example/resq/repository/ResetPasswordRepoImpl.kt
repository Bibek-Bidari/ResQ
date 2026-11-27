package com.example.resq.repository

import com.example.resq.model.ResetPasswordModel
import com.google.firebase.auth.FirebaseAuth

class ResetPasswordRepoImpl : ResetPasswordRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override fun resetPassword(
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

        if (model.newPassword.length < 6) {
            callback(false, "Password must be at least 6 characters long")
            return
        }

        auth.sendPasswordResetEmail(model.email.trim())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Password reset instructions sent. Please check your inbox.")
                } else {
                    callback(false, task.exception?.message ?: "Failed to reset password")
                }
            }
    }

    override fun resendCode(
        email: String,
        callback: (Boolean, String) -> Unit,
    ) {
        if (email.isBlank()) {
            callback(false, "Invalid email address")
            return
        }

        auth.sendPasswordResetEmail(email.trim())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Verification code resent to $email")
                } else {
                    callback(false, task.exception?.message ?: "Failed to resend code")
                }
            }
    }
}
