package com.example.resq.repository

import com.example.resq.model.PoliceAssignmentsModel
import com.example.resq.model.ResqUiStateStore
import java.util.Locale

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
        PoliceResponseStatusManager.validateAndApplyStatus(
            assignmentId = assignmentId,
            newStatus = newStatus,
            callback = callback
        )
    }

    override fun resolveAssignment(
        assignmentId: String,
        resolutionSummary: String,
        callback: (Boolean, String) -> Unit
    ) {
        PoliceResponseStatusManager.validateAndApplyStatus(
            assignmentId = assignmentId,
            newStatus = "RESOLVED",
            resolutionSummary = resolutionSummary,
            callback = callback
        )
    }

    override fun saveProgressNote(
        assignmentId: String,
        note: String,
        callback: (Boolean, String) -> Unit
    ) {
        PoliceResponseStatusManager.appendProgressNote(
            assignmentId = assignmentId,
            note = note,
            callback = callback
        )
    }

    /**
     * S5-T07: Reject an assignment with a mandatory reason and mark it awaiting reassignment.
     * Delegates status validation and RTDB/notification sync to PoliceResponseStatusManager.
     */
    fun rejectAssignment(
        assignmentId: String,
        reason: String,
        callback: (Boolean, String) -> Unit
    ) {
        val trimmedReason = reason.trim()
        if (trimmedReason.isBlank()) {
            callback(false, "Please provide a rejection reason")
            return
        }
        val list = ResqUiStateStore.policeAssignments
        if (list.none { it.assignmentId == assignmentId }) {
            callback(false, "Assignment not found")
            return
        }
        PoliceResponseStatusManager.validateAndApplyStatus(
            assignmentId = assignmentId,
            newStatus = "REJECTED"
        ) { success, message ->
            if (!success) {
                callback(false, message)
                return@validateAndApplyStatus
            }
            val updatedIdx = list.indexOfFirst { it.assignmentId == assignmentId }
            if (updatedIdx >= 0) {
                list[updatedIdx] = list[updatedIdx].copy(etaText = "Awaiting reassignment")
            }
            PoliceResponseStatusManager.appendProgressNote(
                assignmentId = assignmentId,
                note = "Rejection reason: $trimmedReason"
            ) { _, _ ->
                callback(true, "Assignment $assignmentId rejected — awaiting reassignment")
            }
        }
    }

    /**
     * S5-T07: Track reassignment status transitions in memory.
     * Kept local to PoliceAssignmentsRepoImpl so PoliceResponseStatusManager's
     * existing response transition rules remain unchanged.
     */
    fun updateReassignmentStatus(
        assignmentId: String,
        reassignmentStatus: String,
        callback: (Boolean, String) -> Unit
    ) {
        val normalizedStatus = reassignmentStatus.trim().uppercase(Locale.US)
        if (normalizedStatus !in SUPPORTED_REASSIGNMENT_STATUSES) {
            callback(false, "Unsupported reassignment status: $reassignmentStatus")
            return
        }
        val list = ResqUiStateStore.policeAssignments
        val idx = list.indexOfFirst { it.assignmentId == assignmentId }
        if (idx < 0) {
            callback(false, "Assignment not found")
            return
        }
        val curr = list[idx]
        val nextEta = when (normalizedStatus) {
            "REASSIGNMENT_PENDING", "REASSIGNING" -> "Reassigning"
            "REASSIGNED" -> "Reassigned"
            else -> "Awaiting reassignment"
        }
        list[idx] = curr.copy(status = normalizedStatus, etaText = nextEta)
        val msg = when (normalizedStatus) {
            "REASSIGNMENT_PENDING", "REASSIGNING" -> "Case $assignmentId Pending Reassignment"
            "REASSIGNED" -> "Case $assignmentId Reassigned"
            else -> "Case $assignmentId returned to Pending"
        }
        callback(true, msg)
    }

    private companion object {
        val SUPPORTED_REASSIGNMENT_STATUSES = setOf(
            "PENDING",
            "REASSIGNMENT_PENDING",
            "REASSIGNING",
            "REASSIGNED"
        )
    }
}