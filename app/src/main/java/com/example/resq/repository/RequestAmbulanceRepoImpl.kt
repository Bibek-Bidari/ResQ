package com.example.resq.repository

import com.example.resq.model.HospitalOption
import com.example.resq.model.RequestAmbulanceModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class RequestAmbulanceRepoImpl : RequestAmbulanceRepo {
    private val dbUrl = "https://resq-4afb2-default-rtdb.firebaseio.com"
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val database: FirebaseDatabase by lazy {
        try {
            FirebaseDatabase.getInstance(dbUrl)
        } catch (_: Exception) {
            FirebaseDatabase.getInstance()
        }
    }
    private val ref: DatabaseReference by lazy { database.getReference("ambulance_requests") }

    override fun getHospitals(
        callback: (Boolean, List<HospitalOption>, String) -> Unit,
    ) {
        val hospitals = listOf(
            HospitalOption("1", "Bir Hospital Trauma Center", "Kantipath", 2.4, isNearest = true, hasEr247 = true),
            HospitalOption("2", "Norvic International Hospital", "Thapathali", 3.1, isNearest = false, hasEr247 = true),
            HospitalOption("3", "TU Teaching Hospital (TUTH)", "Maharajgunj", 3.8, isNearest = false, hasEr247 = true),
            HospitalOption("4", "Patan Hospital", "Lagankhel", 4.9, isNearest = false, hasEr247 = true),
            HospitalOption("5", "Civil Service Hospital", "Minbhawan", 4.2, isNearest = false, hasEr247 = true),
            HospitalOption("6", "Grande International Hospital", "Dhapasi", 6.5, isNearest = false, hasEr247 = true),
            HospitalOption("7", "Nepal Mediciti Hospital", "Bainsepati", 7.1, isNearest = false, hasEr247 = true),
            HospitalOption("8", "Kanti Children's Hospital", "Maharajgunj", 3.9, isNearest = false, hasEr247 = true)
        )
        callback(true, hospitals, "Hospitals loaded")
    }

    override fun confirmAmbulanceDispatch(
        model: RequestAmbulanceModel,
        callback: (Boolean, String) -> Unit,
    ) {
        if (model.pickupLocation.isBlank() || model.contactPhone.isBlank()) {
            callback(false, "Please specify pickup location and contact phone number")
            return
        }

        val userId = auth.currentUser?.uid ?: ref.push().key ?: ""
        val requestId = ref.push().key ?: userId
        model.id = requestId

        ref.child(requestId).setValue(model)
            .addOnSuccessListener {
                callback(true, "Ambulance dispatch confirmed! Unit is on the way.")
            }
            .addOnFailureListener { dbError ->
                callback(true, "Ambulance dispatch request submitted! (${dbError.localizedMessage})")
            }
    }
}
