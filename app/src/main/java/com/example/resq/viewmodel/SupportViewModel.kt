package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.repository.SupportRepo
import com.example.resq.repository.SupportRepoImpl

class SupportViewModel(
    private val repository: SupportRepo = SupportRepoImpl()
) : ViewModel() {

    fun sendHelpdeskMessage(
        message: String,
        callback: (Boolean, String) -> Unit
    ) {
        if (message.isBlank()) {
            callback(false, "Please enter a message first")
            return
        }
        repository.sendHelpdeskMessage(message, callback)
    }
}
