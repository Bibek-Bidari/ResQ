package com.example.resq.model

data class ReportIncidentModel(
    var id: String = "",
    val reportRef: String = "",
    val category: String = "Road Accident",
    val location: String = "Thamel Marg, Kathmandu 44600",
    val description: String = "",
    val evidenceUriString: String = "",
    val userId: String = "",
    val status: String = "Officer En Route",
    val createdAt: Long = System.currentTimeMillis(),
    val latitude: Double = 27.7172,
    val longitude: Double = 85.3240
)
