package com.example.resq.model

data class EmergencyServiceItem(
    val id: String = "",
    val title: String = "",
    val distanceKm: Double = 0.0,
    val type: String = "Police",
    val actionText: String = "Get Directions"
)

data class DashboardModel(
    val userName: String = "Citizen",
    val userRole: String = "Citizen",
    val userEmail: String = "",
    val notificationCount: Int = 3,
    val emergencyPhone: String = "100",
    val nearbyServices: List<EmergencyServiceItem> = emptyList()
)
