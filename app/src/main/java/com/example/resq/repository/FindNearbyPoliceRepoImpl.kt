package com.example.resq.repository

import com.example.resq.model.FindNearbyPoliceModel
import com.example.resq.model.ResqUiStateStore

class FindNearbyPoliceRepoImpl : FindNearbyPoliceRepo {
    override fun getNearbyPoliceStations(
        query: String,
        callback: (Boolean, FindNearbyPoliceModel, String) -> Unit
    ) {
        val allStations = ResqUiStateStore.nearbyStations
        val filtered = if (query.isBlank()) {
            allStations
        } else {
            allStations.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.address.contains(query, ignoreCase = true)
            }
        }
        callback(
            true,
            FindNearbyPoliceModel(
                searchQuery = query,
                stations = filtered,
                totalWithinRadius = filtered.size
            ),
            "Stations loaded"
        )
    }
}
