package com.example.resq.repository

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

internal const val DEFAULT_MAX_GPS_AGE_MS = 5 * 60 * 1000L

internal fun haversineDistanceKm(
    lat1: Double,
    lng1: Double,
    lat2: Double,
    lng2: Double
): Double {
    val radiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLng / 2) * sin(dLng / 2)
    return radiusKm * 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
}

internal fun selectNextDispatchCandidate(
    incidentLat: Double,
    incidentLng: Double,
    candidates: List<DispatchCandidate>,
    excludedOfficerUids: Set<String> = emptySet(),
    preferredStation: String = "",
    maxGpsAgeMs: Long = DEFAULT_MAX_GPS_AGE_MS,
    nowMillis: Long = System.currentTimeMillis()
): DispatchSelectionResult {
    if (incidentLat == 0.0 && incidentLng == 0.0) {
        return DispatchSelectionResult(
            selectedCandidate = null,
            escalationReason = "Missing valid incident GPS coordinates"
        )
    }

    val eligible = candidates.filter { candidate ->
        if (candidate.uid.isBlank() || candidate.uid in excludedOfficerUids) return@filter false
        val verified = candidate.isVerified ||
            candidate.verificationStatus.equals("Approved", ignoreCase = true)
        if (!verified || !candidate.isOnDuty || !candidate.isAvailable) return@filter false
        if (candidate.latitude == 0.0 && candidate.longitude == 0.0) return@filter false
        val gpsAge = nowMillis - candidate.locationUpdatedAtMillis
        candidate.locationUpdatedAtMillis > 0L && gpsAge in 0L..maxGpsAgeMs
    }

    if (eligible.isEmpty()) {
        return DispatchSelectionResult(
            selectedCandidate = null,
            escalationReason = "No verified on-duty officer available nearby"
        )
    }

    val scored = eligible.map { candidate ->
        val distKm = haversineDistanceKm(incidentLat, incidentLng, candidate.latitude, candidate.longitude)
        val stationBonus = if (preferredStation.isNotBlank() &&
            candidate.station.equals(preferredStation, ignoreCase = true)
        ) -0.5 else 0.0
        Triple(candidate, distKm, distKm + stationBonus)
    }.minByOrNull { it.third }!!

    val roundedKm = ((scored.second * 10.0).roundToInt()) / 10.0
    return DispatchSelectionResult(
        selectedCandidate = scored.first,
        distanceKm = roundedKm,
        escalationReason = null
    )
}
