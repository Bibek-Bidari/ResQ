package com.example.resq.repository

import com.example.resq.model.ResqNotificationItem
import com.example.resq.model.ResqUiStateStore
import com.example.resq.model.SupervisorIncidentMonitorModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction

class SupervisorIncidentMonitorRepoImpl : SupervisorIncidentMonitorRepo {
    private val incidentsRef by lazy {
        runCatching { getResqDatabase().getReference("incident_reports") }.getOrNull()
    }

    override fun getIncidents(callback: (Boolean, SupervisorIncidentMonitorModel, String) -> Unit) {
        evaluateSlaBreaches()
        val list = ResqUiStateStore.supervisorIncidents.toList()
        callback(
            true,
            SupervisorIncidentMonitorModel(
                incidents = list,
                activeCount = list.count { it.isActive },
                resolvedCount = list.count { !it.isActive }
            ),
            "Incidents loaded"
        )
    }

    override fun escalateIncident(incidentId: String, callback: (Boolean, String) -> Unit) {
        val list = ResqUiStateStore.supervisorIncidents
        val idx = list.indexOfFirst { it.incidentId == incidentId }
        if (idx >= 0) {
            val curr = list[idx]
            list[idx] = curr.copy(
                priority = "HIGH",
                slaBreached = true,
                timelineEvents = curr.timelineEvents + ("Now" to "Supervisor Escalated Response")
            )
            callback(true, "Escalated $incidentId")
        } else {
            callback(false, "Incident not found")
        }
    }

    override fun assignSupportingOfficer(
        incidentId: String,
        officerName: String,
        officerBadge: String,
        callback: (Boolean, String) -> Unit
    ) {
        val trimmedName = officerName.trim()
        if (trimmedName.isBlank()) {
            callback(false, "Please select an eligible supporting officer")
            return
        }

        val list = ResqUiStateStore.supervisorIncidents
        val idx = list.indexOfFirst { it.incidentId == incidentId }
        if (idx < 0) {
            callback(false, "Incident not found")
            return
        }

        val curr = list[idx]
        if (!curr.isActive) {
            callback(false, "Cannot assign supporting officer to a resolved incident")
            return
        }
        if (curr.assignedOfficer.contains(trimmedName, ignoreCase = true)) {
            callback(false, "$trimmedName is already the primary officer")
            return
        }

        val label = if (officerBadge.isNotBlank()) "$trimmedName ($officerBadge)" else trimmedName
        if (curr.supportingOfficers.any { it.equals(label, ignoreCase = true) }) {
            callback(false, "$trimmedName is already assigned as support")
            return
        }

        val updatedSupport = curr.supportingOfficers + label
        list[idx] = curr.copy(
            supportingOfficers = updatedSupport,
            timelineEvents = curr.timelineEvents + ("Now" to "Supporting Officer Assigned: $label")
        )

        incidentsRef?.child(incidentId)?.child("supportingOfficers")?.setValue(updatedSupport)
        ResqUiStateStore.notifications.add(
            0,
            ResqNotificationItem(
                id = "SUPP-${System.currentTimeMillis()}",
                category = "SUPPORT ASSIGNMENT",
                title = "Supporting Dispatch — $incidentId",
                body = "Assigned $label as supporting unit (Primary: ${curr.assignedOfficer}).",
                timeAgo = "Just now",
                isUnread = true,
                targetScreen = "POLICE_INCIDENT_DETAIL",
                incidentId = incidentId
            )
        )
        callback(true, "Supporting officer $trimmedName assigned to $incidentId")
    }

    override fun reassignPrimaryOfficer(
        incidentId: String,
        newOfficerName: String,
        newOfficerBadge: String,
        reason: String,
        callback: (Boolean, String) -> Unit
    ) {
        val trimmedOfficer = newOfficerName.trim()
        val trimmedReason = reason.trim()
        if (trimmedOfficer.isBlank()) {
            callback(false, "Please select a replacement police officer")
            return
        }
        if (trimmedReason.isBlank()) {
            callback(false, "Please enter a reassignment reason")
            return
        }

        val list = ResqUiStateStore.supervisorIncidents
        val idx = list.indexOfFirst { it.incidentId == incidentId }
        if (idx < 0) {
            callback(false, "Incident not found")
            return
        }
        val curr = list[idx]
        if (!curr.isActive) {
            callback(false, "Cannot reassign a resolved incident")
            return
        }

        val now = System.currentTimeMillis()
        val prevOfficer = curr.assignedOfficer
        val updatedBadge = newOfficerBadge.trim().ifBlank { curr.officerBadge }

        list[idx] = curr.copy(
            assignedOfficer = trimmedOfficer,
            officerBadge = updatedBadge,
            status = "ASSIGNED",
            assignedAtMillis = now,
            slaBreached = false,
            timelineEvents = curr.timelineEvents + ("Now" to "Reassigned from $prevOfficer to $trimmedOfficer ($trimmedReason)")
        )

        incidentsRef?.child(incidentId)?.runTransaction(object : Transaction.Handler {
            override fun doTransaction(currentData: MutableData): Transaction.Result {
                currentData.child("assignedOfficer").value = trimmedOfficer
                currentData.child("officerBadge").value = updatedBadge
                currentData.child("reassignmentReason").value = trimmedReason
                currentData.child("previousOfficer").value = prevOfficer
                currentData.child("reassignedAt").value = now
                return Transaction.success(currentData)
            }

            override fun onComplete(error: DatabaseError?, committed: Boolean, snapshot: DataSnapshot?) = Unit
        })

        ResqUiStateStore.notifications.add(
            0,
            ResqNotificationItem(
                id = "REASSN-$now",
                category = "REASSIGNMENT",
                title = "Incident $incidentId Reassigned",
                body = "Primary officer updated to $trimmedOfficer. Reason: $trimmedReason",
                timeAgo = "Just now",
                isUnread = true,
                isEmergency = true,
                targetScreen = "POLICE_INCIDENT_DETAIL",
                incidentId = incidentId
            )
        )
        callback(true, "Reassigned $incidentId to $trimmedOfficer")
    }

    override fun evaluateSlaBreaches(slaLimitMinutes: Long, nowMillis: Long): List<String> {
        val thresholdMs = slaLimitMinutes.coerceAtLeast(1L) * 60_000L
        val breachedIds = mutableListOf<String>()
        val list = ResqUiStateStore.supervisorIncidents
        for (i in list.indices) {
            val item = list[i]
            val breached = item.isActive &&
                !item.status.equals("ARRIVED", ignoreCase = true) &&
                (nowMillis - item.assignedAtMillis) > thresholdMs
            if (breached) breachedIds.add(item.incidentId)
            if (item.slaBreached != breached) {
                list[i] = item.copy(slaBreached = breached)
            }
        }
        return breachedIds
    }
}
