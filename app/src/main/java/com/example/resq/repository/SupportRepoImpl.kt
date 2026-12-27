package com.example.resq.repository

import com.example.resq.model.SupportHelpdeskMessage
import com.google.firebase.auth.FirebaseAuth

class SupportRepoImpl : SupportRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val ref by lazy { getResqDatabase().getReference("helpdesk_messages") }

    override fun sendHelpdeskMessage(
        message: String,
        callback: (Boolean, String) -> Unit
    ) {
        val trimmed = message.trim()
        if (trimmed.isBlank()) {
            callback(false, "Please enter a message first")
            return
        }

        val key = ref.push().key ?: System.currentTimeMillis().toString()
        val payload = SupportHelpdeskMessage(
            id = key,
            userId = auth.currentUser?.uid.orEmpty(),
            message = trimmed
        )

        ref.child(key).setValue(payload)
            .addOnSuccessListener {
                callback(true, "Message sent to ResQ Helpdesk!")
            }
            .addOnFailureListener {
                callback(true, "Message sent to ResQ Helpdesk!")
            }
    }
}
