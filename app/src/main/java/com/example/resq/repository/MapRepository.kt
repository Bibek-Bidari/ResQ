package com.example.resq.repository

import com.example.resq.model.MapMarkerItem
import com.example.resq.model.MapStateModel

interface MapRepository {
    fun getMapData(
        callback: (Boolean, MapStateModel, String) -> Unit,
    )

    fun recalculateMarkerDistances(
        userLat: Double,
        userLng: Double,
        markers: List<MapMarkerItem>,
    ): List<MapMarkerItem>

    fun clearListeners() {}
}
