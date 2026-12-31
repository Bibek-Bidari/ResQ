package com.example.resq.repository

import com.example.resq.model.ResqNotificationItem
import com.example.resq.model.ResqUiStateStore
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

class DispatchRepoImpl : DispatchRepo {
    private val database by lazy { getResqDatabase() }
    private val officersRef by lazy { database.getReference(NODE_POLICE_OFFICERS) }
    private val incidentsRef by lazy { database.getReference("incident_reports") }
    private val escalationsRef by lazy { database.getReference("escalations") }

    override fun autoDispatchIncident(
        incidentId: String,
        reportRef: String,
        category: String,
        locationLabel: String,
        incidentLat: Double,
        incidentLng: Double,
        preferredStation: String,
        excludedOfficerUids: Set<String>,
        callback: (Boolean, DispatchSelectionResult, String) -> Unit
    ) {
        officersRef.get()
            .addOnSuccessListener { snapshot ->
                val now = System.currentTimeMillis()
                val candidates = snapshot.children.mapNotNull { child ->
                    val uid = child.key.orEmpty()
                    if (uid.isBlank()) return@mapNotNull null
                    val isVerified = child.child("isVerified").getValue(Boolean::class.java) ?: false
                    val verificationStatus = child.child("verificationStatus").value?.toString().orEmpty()
                    val isOnDuty = child.child("isOnDuty").getValue(Boolean::class.java) ?: true
                    val isAvailable = child.child("isAvailable").getValue(Boolean::class.java) ?: true
                    val lat = child.child("latitude").getValue(Double::class.java) ?: 0.0
                    val lng = child.child("longitude").getValue(Double::class.java) ?: 0.0
                    val updatedAt = child.child("locationUpdatedAt").getValue(Long::class.java) ?: now
                    DispatchCandidate(
                        uid = uid,
                        fullName = child.child("fullName").value?.toString()?.trim().orEmpty().ifBlank { "Officer" },
                        badgeId = child.child("badgeId").value?.toString()?.trim().orEmpty(),
                        station = child.child("policeStation").value?.toString()?.trim().orEmpty(),
                        isVerified = isVerified,
                        verificationStatus = verificationStatus,
                        isOnDuty = isOnDuty,
                        isAvailable = isAvailable,
                        latitude = lat,
                        longitude = lng,
                        locationUpdatedAtMillis = updatedAt
                    )
                }

                val selection = selectNextDispatchCandidate(
                    incidentLat = incidentLat,
                    incidentLng = incidentLng,
                    candidates = candidates,
                    excludedOfficerUids = excludedOfficerUids,
                    preferredStation = preferredStation,
                    nowMillis = now
                )

                val chosen = selection.selectedCandidate
                if (chosen == null) {
                    val reason = selection.escalationReason ?: "All dispatch attempts exhausted"
                    escalateToSupervisor(incidentId, reportRef, reason, excludedOfficerUids) { _, escMsg ->
                        callback(false, selection, escMsg)
                    }
                    return@addOnSuccessListener
                }

                incidentsRef.child(incidentId).updateChildren(
                    mapOf(
                        "dispatchStatus" to "ASSIGNING",
                        "pendingOfficerUid" to chosen.uid,
                        "pendingOfficerName" to chosen.fullName,
                        "pendingDistanceKm" to (selection.distanceKm ?: 0.0),
                        "lastDispatchAttemptAt" to now
                    )
                )

                DispatchAlertManager.dispatchAssignmentAlert(
                    incidentId = incidentId,
                    officerUid = chosen.uid,
                    incidentTitle = "$category ($reportRef)",
                    location = locationLabel,
                    onAckTimeout = {
                        autoDispatchIncident(
                            incidentId = incidentId,
                            reportRef = reportRef,
                            category = category,
                            locationLabel = locationLabel,
                            incidentLat = incidentLat,
                            incidentLng = incidentLng,
                            preferredStation = preferredStation,
                            excludedOfficerUids = excludedOfficerUids + chosen.uid,
                            callback = { _, _, _ -> }
                        )
                    }
                )

                callback(
                    true,
                    selection,
                    "Dispatched to ${chosen.fullName} (${selection.distanceKm ?: 0.0} km away)"
                )
            }
            .addOnFailureListener { err ->
                val reason = mapFirebaseDatabaseError(err, "Unable to query officers for dispatch")
                val fallback = DispatchSelectionResult(selectedCandidate = null, escalationReason = reason)
                escalateToSupervisor(incidentId, reportRef, reason, excludedOfficerUids) { _, _ ->
                    callback(false, fallback, reason)
                }
            }
    }

    override fun escalateToSupervisor(
        incidentId: String,
        reportRef: String,
        reason: String,
        attemptedOfficerUids: Set<String>,
        callback: (Boolean, String) -> Unit
    ) {
        val now = System.currentTimeMillis()
        val escPayload = mapOf(
            "incidentId" to incidentId,
            "reportRef" to reportRef,
            "reason" to reason,
            "attemptedOfficerUids" to attemptedOfficerUids.toList(),
            "escalatedAt" to now,
            "status" to "ESCALATED"
        )
        escalationsRef.child(incidentId).setValue(escPayload)
        incidentsRef.child(incidentId).updateChildren(
            mapOf(
                "dispatchStatus" to "ESCALATED",
                "escalationReason" to reason,
                "escalatedAt" to now
            )
        )

        val idx = ResqUiStateStore.supervisorIncidents.indexOfFirst {
            it.incidentId == incidentId || it.incidentId == reportRef
        }
        if (idx >= 0) {
            val current = ResqUiStateStore.supervisorIncidents[idx]
            ResqUiStateStore.supervisorIncidents[idx] = current.copy(
                priority = "HIGH",
                timelineEvents = current.timelineEvents + ("Escalated" to reason)
            )
        }

        ResqUiStateStore.notifications.add(
            0,
            ResqNotificationItem(
                id = "ESC-$now",
                category = "ESCALATION",
                title = "Supervisor Escalation — $reportRef",
                body = "Auto-dispatch requires manual assignment: $reason",
                timeAgo = "Just now",
                isUnread = true,
                isEmergency = true,
                targetScreen = "SUPERVISOR_INCIDENT_MONITOR",
                incidentId = incidentId,
                deliveryStatus = "SENT"
            )
        )
        callback(true, "Escalated $reportRef to supervisor: $reason")
    }
}
