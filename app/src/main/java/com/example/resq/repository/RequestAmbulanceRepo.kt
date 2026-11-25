package com.example.resq.repository

import com.example.resq.model.HospitalOption
import com.example.resq.model.RequestAmbulanceModel

interface RequestAmbulanceRepo {
    fun getHospitals(
        callback: (Boolean, List<HospitalOption>, String) -> Unit,
    )

    fun confirmAmbulanceDispatch(
        model: RequestAmbulanceModel,
        callback: (Boolean, String) -> Unit,
    )
}
