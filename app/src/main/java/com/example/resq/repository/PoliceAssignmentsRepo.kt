package com.example.resq.repository

import com.example.resq.model.PoliceAssignmentsModel

interface PoliceAssignmentsRepo {
    fun getAssignments(
        callback: (Boolean, PoliceAssignmentsModel, String) -> Unit
    )

    fun updateResponseStatus(
        assignmentId: String,
        newStatus: String,
        callback: (Boolean, String) -> Unit
    )

    fun resolveAssignment(
        assignmentId: String,
        resolutionSummary: String,
        callback: (Boolean, String) -> Unit
    ) {
        updateResponseStatus(assignmentId, "RESOLVED", callback)
    }

    fun saveProgressNote(
        assignmentId: String,
        note: String,
        callback: (Boolean, String) -> Unit
    )
}
