package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.ForgetPasswordModel
import com.example.resq.repository.ForgetPasswordRepo
import com.example.resq.repository.ForgetPasswordRepoImpl

class ForgetPasswordViewModel(
    private val repository: ForgetPasswordRepo = ForgetPasswordRepoImpl()
) : ViewModel() {

    fun sendResetCode(
        model: ForgetPasswordModel,
        callback: (Boolean, String) -> Unit,
    ) {
        if (model.email.isBlank()) {
            callback(false, "Please enter your registered email address")
            return
        }

        repository.sendResetCode(model, callback)
    }
}
