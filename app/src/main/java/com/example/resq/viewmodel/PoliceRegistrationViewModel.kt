package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.PoliceRegistrationModel
import com.example.resq.repository.PoliceRegistrationRepo
import com.example.resq.repository.PoliceRegistrationRepoImpl
import com.example.resq.repository.isValidEmailFormat

class PoliceRegistrationViewModel(
    private val repository: PoliceRegistrationRepo = PoliceRegistrationRepoImpl()
) : ViewModel() {

    fun registerPoliceOfficer(
        model: PoliceRegistrationModel,
        callback: (Boolean, String) -> Unit,
    ) {
        if (model.fullName.isBlank() || model.badgeId.isBlank() || model.phoneNumber.isBlank() ||
            model.email.isBlank() || model.password.isBlank()
        ) {
            callback(false, "Please fill in all required fields")
            return
        }

        if (!isValidEmailFormat(model.email)) {
            callback(false, "Please enter a valid official email address")
            return
        }

        if (model.password.length < 6) {
            callback(false, "Password must be at least 6 characters long")
            return
        }

        if (!model.agreedToTerms) {
            callback(false, "You must confirm your Nepal Police credentials and agree to the Terms of Service")
            return
        }

        repository.registerPoliceOfficer(model, callback)
    }
}
