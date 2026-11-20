package com.example.resq.repository

import com.example.resq.model.ResqCreateAccountModel

interface ResqCreateAccountRepo {
    fun createAccount(
        model: ResqCreateAccountModel,
        callback: (Boolean, String) -> Unit,
    )
}
