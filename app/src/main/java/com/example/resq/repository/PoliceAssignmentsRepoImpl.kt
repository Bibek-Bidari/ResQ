package com.example.resq.repository

import com.example.resq.model.PoliceAssignmentsModel
import com.example.resq.model.ResqUiStateStore

class PoliceAssignmentsRepoImpl : PoliceAssignmentsRepo {
    override fun getAssignments(callback: (Boolean, PoliceAssignmentsModel, String) -> Unit) {
        val list = ResqUiStateStore.policeAssignments.toList()
        callback(
            true,
            PoliceAssignmentsModel(
                assignments = list,
                pendingCount = list.count { it.status == "PENDING" },
                activeCount = list.count {
                    it.status == "ACCEPTED" || it.status == "ON THE WAY" || it.status == "ARRIVED"
                },
                doneCount = list.count { it.status == "RESOLVED" }
            ),
            "Assignments loaded"
        )
    }

    override fun updateResponseStatus(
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
        val nextEta = when (newStatus) {
            "ARRIVED" -> "On Scene"
            "RESOLVED" -> "Closed"
            else -> curr.etaText
        }
        list[idx] = curr.copy(status = newStatus, etaText = nextEta)
        val msg = when (newStatus) {
            "ARRIVED" -> "Marked Arrived — Citizen Notified"
            "RESOLVED" -> "Case $assignmentId Resolved"
            else -> "Status: On the Way"
        }
        callback(true, msg)
    }

    override fun saveProgressNote(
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
        if (idx >= 0) {
            list[idx] = list[idx].copy(notes = trimmed)
            callback(true, "Progress note saved")
        } else {
            callback(false, "Assignment not found")
        }
    }
}
