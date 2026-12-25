package com.example.resq.model

data class FindNearbyPoliceModel(
    val searchQuery: String = "",
    val stations: List<NearbyPoliceStationItem> = emptyList(),
    val totalWithinRadius: Int = 0
)
