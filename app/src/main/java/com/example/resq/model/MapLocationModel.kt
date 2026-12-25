package com.example.resq.model

data class MapMarkerItem(
    val id: String = "",
    val name: String = "",
    val category: String = "Police",
    val address: String = "",
    val distanceKm: Double = 0.0,
    val phone: String = "100",
    val latitude: Double = 27.7172,
    val longitude: Double = 85.3240,
    val isOpen247: Boolean = true,
    val isAvailable: Boolean = true
)

data class MapStateModel(
    val userLocationName: String = "Durbar Marg, Kathmandu",
    val userLatitude: Double = 27.7152,
    val userLongitude: Double = 85.3123,
    val markers: List<MapMarkerItem> = emptyList(),
    val selectedMarkerId: String? = null
)
