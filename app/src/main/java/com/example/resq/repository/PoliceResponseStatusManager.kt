package com.example.resq.repository

import com.example.resq.model.ResqUiStateStore
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Validates Police response status transitions (ACCEPTED -> ON THE WAY -> ARRIVED -> RESOLVED)
 * and maintains append-only timestamped progress notes with RTDB persistence (S6-T04).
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
        list[idx] = curr.copy(status = normalizedNext, etaText = nextEta)

        syncAssignmentFieldsToRtdb(
            assignmentId = assignmentId,
            updates = mapOf(
                "status" to normalizedNext,
                "etaText" to nextEta,
                "updatedAt" to System.currentTimeMillis()
            )
        )

        val msg = when (normalizedNext) {
            "ARRIVED" -> "Marked Arrived — Citizen Notified"
            "RESOLVED" -> "Case $assignmentId Resolved"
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
        }
    }
}
