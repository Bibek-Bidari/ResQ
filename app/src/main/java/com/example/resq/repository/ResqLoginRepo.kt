package com.example.resq.repository

import com.example.resq.model.ResqLoginModel
import com.example.resq.model.ResqUserProfile

interface ResqLoginRepo {
    fun login(
        model: ResqLoginModel,
        callback: (Boolean, String) -> Unit,
    )

    fun loginWithProfile(
        model: ResqLoginModel,
        callback: (Boolean, String, ResqUserProfile?) -> Unit,
    )

    fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit,
    )
}
