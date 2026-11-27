package com.example.resq.repository

import com.example.resq.model.ForgetPasswordModel
import com.google.firebase.auth.FirebaseAuth

class ForgetPasswordRepoImpl : ForgetPasswordRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override fun sendResetCode(
        model: ForgetPasswordModel,
        callback: (Boolean, String) -> Unit,
    ) {
        if (model.email.isBlank()) {
            callback(false, "Please enter your registered email address")
            return
        }

        auth.sendPasswordResetEmail(model.email.trim())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Password reset instructions sent to ${model.email}")
                } else {
                    callback(false, task.exception?.message ?: "Failed to send password reset email")
                }
            }
    }
}
