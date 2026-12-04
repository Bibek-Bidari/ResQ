package com.example.resq.model

data class SupportHelpdeskMessage(
    var id: String = "",
    val userId: String = "",
    val message: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class SupportModel(
    val policeNumber: String = "100",
    val ambulanceNumber: String = "102",
    val fireNumber: String = "101",
    val helpdeskMessage: String = ""
)
