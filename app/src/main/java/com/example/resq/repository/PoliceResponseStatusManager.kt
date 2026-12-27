package com.example.resq.repository

import com.example.resq.model.ResqUiStateStore
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Validates Police response status transitions (ACCEPTED -> ON THE WAY -> ARRIVED -> RESOLVED),
 * maintains append-only timestamped progress notes, archives closed cases, stops live tracking,
 * and triggers privacy-scoped Citizen alerts (S6-T04, S6-T05).
 */
object PoliceResponseStatusManager {
    private val allowedTransitions: Map<String, Set<String>> = mapOf(
        "PENDING" to setOf("ACCEPTED", "REJECTED"),
        "ACCEPTED" to setOf("ON THE WAY"),
        "ON THE WAY" to setOf("ARRIVED"),
        "ARRIVED" to setOf("RESOLVED"),
        "RESOLVED" to emptySet(),
        "REJECTED" to emptySet()
    )

    fun isTransitionAllowed(currentStatus: String, nextStatus: String): Boolean {
        val current = currentStatus.uppercase(Locale.US).trim()
        val next = nextStatus.uppercase(Locale.US).trim()
        if (current == next) return true
        return allowedTransitions[current]?.contains(next) == true
    }

    fun validateAndApplyStatus(
        assignmentId: String,
        newStatus: String,
        resolutionSummary: String = "",
        callback: (Boolean, String) -> Unit
    ) {
        val list = ResqUiStateStore.policeAssignments
        val idx = list.indexOfFirst { it.assignmentId == assignmentId }
        if (idx < 0) {
            callback(false, "Assignment not found")
            return
        }
        val curr = list[idx]
        val normalizedNext = newStatus.uppercase(Locale.US).trim()
        if (!isTransitionAllowed(curr.status, normalizedNext)) {
            callback(false, "Invalid transition: ${curr.status} cannot move directly to $normalizedNext")
            return
        }

        val nextEta = when (normalizedNext) {
            "ARRIVED" -> "On Scene"
            "RESOLVED" -> "Closed"
            else -> curr.etaText
        }

        var updatedNotes = curr.notes
        if (normalizedNext == "RESOLVED" && resolutionSummary.isNotBlank()) {
            val stamp = SimpleDateFormat("HH:mm", Locale.US).format(Date())
            val closureLine = "[$stamp] RESOLVED: ${resolutionSummary.trim()}"
            updatedNotes = if (updatedNotes.isBlank()) closureLine else "$updatedNotes\n$closureLine"
        }

        list[idx] = curr.copy(status = normalizedNext, etaText = nextEta, notes = updatedNotes)

        // Sync Citizen tracking list state
        val reportIdx = ResqUiStateStore.citizenReports.indexOfFirst { it.reportId == assignmentId }
        if (reportIdx >= 0) {
            val rep = ResqUiStateStore.citizenReports[reportIdx]
            val citizenStatus = when (normalizedNext) {
                "ON THE WAY" -> "Officer En Route"
                "ARRIVED" -> "Officer Arrived"
                "RESOLVED" -> "Resolved"
                else -> rep.status
            }
            ResqUiStateStore.citizenReports[reportIdx] = rep.copy(
                status = citizenStatus,
                isActive = normalizedNext != "RESOLVED",
                etaText = if (normalizedNext == "RESOLVED") "Completed" else nextEta
            )
        }

        val trackingActive = normalizedNext != "RESOLVED"
        val rtdbUpdates = mutableMapOf<String, Any>(
            "status" to normalizedNext,
            "etaText" to nextEta,
            "notes" to updatedNotes,
            "trackingActive" to trackingActive,
            "updatedAt" to System.currentTimeMillis()
        )
        if (normalizedNext == "RESOLVED") {
            rtdbUpdates["archived"] = true
            rtdbUpdates["closedAt"] = System.currentTimeMillis()
        }
        syncAssignmentFieldsToRtdb(assignmentId, rtdbUpdates)

        // Trigger privacy-scoped Citizen status notification (S6-T05 / S6-T11)
        NotificationsRepoImpl().sendCitizenStatusNotification(
            citizenUid = "citizen_${assignmentId.replace("#", "")}",
            incidentId = assignmentId,
            newStatus = normalizedNext,
            message = when (normalizedNext) {
                "ARRIVED" -> "Responding officer has arrived at ${curr.location}."
                "RESOLVED" -> "Emergency case $assignmentId has been marked Resolved and archived."
                else -> "Responding officer status updated to $normalizedNext."
            }
        ) { _, _ -> }

        val msg = when (normalizedNext) {
            "ARRIVED" -> "Marked Arrived — Citizen Notified"
            "RESOLVED" -> "Case $assignmentId Resolved & Archived"
            "ON THE WAY" -> "Status updated: On the Way"
            else -> "Status updated: $normalizedNext"
        }
        callback(true, msg)
    }

    fun appendProgressNote(
        assignmentId: String,
        note: String,
        callback: (Boolean, String) -> Unit
    ) {
        val trimmed = note.trim()
        if (trimmed.isBlank()) {
            callback(false, "Enter a progress note first")
            return
        }
        val list = ResqUiStateStore.policeAssignments
        val idx = list.indexOfFirst { it.assignmentId == assignmentId }
        if (idx < 0) {
            callback(false, "Assignment not found")
            return
        }
        val stamp = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        val entry = "[$stamp] $trimmed"
        val curr = list[idx]
        val combinedNotes = if (curr.notes.isBlank()) entry else "${curr.notes}\n$entry"
        list[idx] = curr.copy(notes = combinedNotes)

        syncAssignmentFieldsToRtdb(
            assignmentId = assignmentId,
            updates = mapOf(
                "notes" to combinedNotes,
                "lastNoteAt" to System.currentTimeMillis()
            )
        )
        callback(true, "Progress note appended")
    }

    private fun syncAssignmentFieldsToRtdb(assignmentId: String, updates: Map<String, Any>) {
        val safeKey = assignmentId.replace("#", "")
        runCatching {
            val db = FirebaseDatabase.getInstance().reference
            db.child("police_assignments").child(safeKey).updateChildren(updates)
            db.child("incidents").child(safeKey).updateChildren(updates)
        }
    }
}
