package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.ResqLoginModel
import com.example.resq.model.ResqUserProfile
import com.example.resq.repository.ResqLoginRepo
import com.example.resq.repository.ResqLoginRepoImpl
import com.example.resq.repository.isValidEmailFormat

class ResqLoginViewModel(
    private val repository: ResqLoginRepo = ResqLoginRepoImpl()
) : ViewModel() {

    fun login(
        email: String,
        password: String,
        role: String,
        rememberMe: Boolean,
        callback: (Boolean, String) -> Unit,
    ) {
        loginWithProfile(email, password, role, rememberMe) { success, message, _ ->
            callback(success, message)
        }
    }

    fun loginWithProfile(
        email: String,
        password: String,
        role: String,
        rememberMe: Boolean,
        callback: (Boolean, String, ResqUserProfile?) -> Unit,
    ) {
        if (email.isBlank() || password.isBlank()) {
            callback(false, "Please fill in all fields", null)
            return
        }
        if (!isValidEmailFormat(email)) {
            callback(false, "Please enter a valid email address", null)
            return
        }

        val model = ResqLoginModel(
            email = email.trim(),
            password = password,
            role = role,
            rememberMe = rememberMe,
        )
        repository.loginWithProfile(model, callback)
    }

    fun forgetPassword(email: String, callback: (Boolean, String) -> Unit) {
        repository.forgetPassword(email.trim(), callback)
    }
}
