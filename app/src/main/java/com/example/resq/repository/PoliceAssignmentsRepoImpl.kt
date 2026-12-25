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
}
