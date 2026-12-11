package com.example.resq.repository

import com.example.resq.model.FindNearbyPoliceModel

interface FindNearbyPoliceRepo {
    fun getNearbyPoliceStations(
        query: String = "",
        callback: (Boolean, FindNearbyPoliceModel, String) -> Unit
    )
}
