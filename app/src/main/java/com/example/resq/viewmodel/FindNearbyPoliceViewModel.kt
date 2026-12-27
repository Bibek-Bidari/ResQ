package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.FindNearbyPoliceModel
import com.example.resq.repository.FindNearbyPoliceRepo
import com.example.resq.repository.FindNearbyPoliceRepoImpl

class FindNearbyPoliceViewModel(
    private val repository: FindNearbyPoliceRepo = FindNearbyPoliceRepoImpl()
) : ViewModel() {

    fun getNearbyPoliceStations(
        query: String = "",
        callback: (Boolean, FindNearbyPoliceModel, String) -> Unit
    ) {
        repository.getNearbyPoliceStations(query, callback)
    }
}
