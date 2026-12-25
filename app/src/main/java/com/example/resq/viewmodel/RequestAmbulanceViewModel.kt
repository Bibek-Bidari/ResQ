package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.HospitalOption
import com.example.resq.model.RequestAmbulanceModel
import com.example.resq.repository.RequestAmbulanceRepo
import com.example.resq.repository.RequestAmbulanceRepoImpl

class RequestAmbulanceViewModel(
    private val repository: RequestAmbulanceRepo = RequestAmbulanceRepoImpl()
) : ViewModel() {

    fun getHospitals(
        callback: (Boolean, List<HospitalOption>, String) -> Unit,
    ) {
        repository.getHospitals(callback)
    }

    fun confirmAmbulanceDispatch(
        model: RequestAmbulanceModel,
        callback: (Boolean, String) -> Unit,
    ) {
        if (model.pickupLocation.isBlank() || model.contactPhone.isBlank()) {
            callback(false, "Please specify pickup location and contact phone number")
            return
        }

        repository.confirmAmbulanceDispatch(model, callback)
    }
}
