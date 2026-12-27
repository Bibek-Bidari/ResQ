package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.ResqCreateAccountModel
import com.example.resq.repository.ResqCreateAccountRepo
import com.example.resq.repository.ResqCreateAccountRepoImpl
import com.example.resq.repository.isValidEmailFormat

class ResqCreateAccountViewModel(
    private val repository: ResqCreateAccountRepo = ResqCreateAccountRepoImpl()
) : ViewModel() {

    fun createAccount(
        model: ResqCreateAccountModel,
        callback: (Boolean, String) -> Unit,
    ) {
        if (model.fullName.isBlank() || model.phoneNumber.isBlank() || model.email.isBlank() || model.password.isBlank()) {
            callback(false, "Please fill in all required fields")
            return
        }

        if (!isValidEmailFormat(model.email)) {
            callback(false, "Please enter a valid email address")
            return
        }

        if (model.password.length < 6) {
            callback(false, "Password must be at least 6 characters long")
            return
        }

        if (!model.agreedToTerms) {
            callback(false, "You must agree to the Terms of Service & Privacy Policy")
            return
        }

        repository.createAccount(model, callback)
    }
}
