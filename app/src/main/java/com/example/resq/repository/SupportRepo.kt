package com.example.resq.repository

import com.example.resq.model.SupportHelpdeskMessage

interface SupportRepo {
    fun sendHelpdeskMessage(
        message: String,
        callback: (Boolean, String) -> Unit
    )
}
