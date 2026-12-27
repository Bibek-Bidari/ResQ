package com.example.resq.repository

data class DispatchCandidate(
    val uid: String,
    val fullName: String,
    val badgeId: String,
    val station: String,
    val isVerified: Boolean,
    val verificationStatus: String = "Pending",
    val isOnDuty: Boolean = true,
    val isAvailable: Boolean = true,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val locationUpdatedAtMillis: Long = 0L
)

data class DispatchSelectionResult(
    val selectedCandidate: DispatchCandidate?,
    val distanceKm: Double? = null,
    val escalationReason: String? = null
)
