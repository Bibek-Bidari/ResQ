package com.example.resq.model

data class ResqRegistrationModel(
    var id: String = "",
    var role: String = "Citizen",
    var fullName: String = "",
    var countryCode: String = "+977",
    var mobileNumber: String = "",
    var password: String = "",
    var agreedToTerms: Boolean = true
)
