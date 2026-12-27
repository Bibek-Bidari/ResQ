package com.example.resq.repository

import com.example.resq.model.PoliceRegistrationModel

interface PoliceRegistrationRepo {
    fun registerPoliceOfficer(
        model: PoliceRegistrationModel,
        callback: (Boolean, String) -> Unit,
    )
}
