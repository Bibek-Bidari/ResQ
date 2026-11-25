package com.example.resq.repository

import com.example.resq.model.ResqRegistrationModel

interface ResqRegistrationRepo {
    fun registerUser(
        model: ResqRegistrationModel,
        callback: (Boolean, String) -> Unit,
    )

    fun getUserRegistration(
        id: String,
        callback: (Boolean, String, ResqRegistrationModel?) -> Unit,
    )

    fun getAllUserRegistrations(
        callback: (Boolean, String, List<ResqRegistrationModel>?) -> Unit,
    )

    fun updateUserRegistration(
        id: String,
        model: ResqRegistrationModel,
        callback: (Boolean, String) -> Unit,
    )

    fun deleteUserRegistration(
        id: String,
        callback: (Boolean, String) -> Unit,
    )
}
