package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.MapMarkerItem
import com.example.resq.model.MapStateModel
import com.example.resq.repository.MapRepository
import com.example.resq.repository.MapRepositoryImpl

class MapViewModel(
    private val repository: MapRepository = MapRepositoryImpl()
) : ViewModel() {

    fun getMapData(
        callback: (Boolean, MapStateModel, String) -> Unit,
    ) {
        repository.getMapData(callback)
    }

    fun recalculateMarkerDistances(
        userLat: Double,
        userLng: Double,
        markers: List<MapMarkerItem>,
    ): List<MapMarkerItem> {
        return repository.recalculateMarkerDistances(userLat, userLng, markers)
    }

    override fun onCleared() {
        super.onCleared()
        repository.clearListeners()
    }
}
