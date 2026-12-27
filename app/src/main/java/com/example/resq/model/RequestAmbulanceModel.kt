package com.example.resq.model

data class HospitalOption(
    val id: String = "",
    val name: String = "",
    val location: String = "",
    val distanceKm: Double = 0.0,
    val isNearest: Boolean = false,
    val hasEr247: Boolean = true
)

data class RequestAmbulanceModel(
    var id: String = "",
    val ambulanceUnit: String = "Bir Hospital ALS Unit 02",
    val estimatedArrival: String = "5–7 mins",
    val emergencyType: String = "Trauma / Accident",
    val pickupLocation: String = "Durbar Marg, Near Narayanhiti Gate",
    val patientCount: Int = 1,
    val contactPhone: String = "+977-9841234567",
    val selectedHospital: String = "Bir Hospital Trauma Center",
    val status: String = "Pending Dispatch"
)
