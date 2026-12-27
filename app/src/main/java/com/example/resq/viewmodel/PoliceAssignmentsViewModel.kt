package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.PoliceAssignmentsModel
import com.example.resq.repository.PoliceAssignmentsRepo
import com.example.resq.repository.PoliceAssignmentsRepoImpl
import com.example.resq.utils.NotificationDeepLinkHelper

class PoliceAssignmentsViewModel(
    private val repository: PoliceAssignmentsRepo = PoliceAssignmentsRepoImpl()
) : ViewModel() {

    fun getAssignments(callback: (Boolean, PoliceAssignmentsModel, String) -> Unit) {
        repository.getAssignments { ok, model, msg ->
            if (ok) {
                NotificationDeepLinkHelper.syncPendingAssignmentAlerts(model.assignments) { _, _ -> }
            }
            callback(ok, model, msg)
        }
    }

    fun updateResponseStatus(assignmentId: String, newStatus: String, callback: (Boolean, String) -> Unit) {
        repository.updateResponseStatus(assignmentId, newStatus, callback)
    }

    fun resolveAssignment(assignmentId: String, resolutionSummary: String, callback: (Boolean, String) -> Unit) {
        repository.resolveAssignment(assignmentId, resolutionSummary, callback)
    }

    fun saveProgressNote(assignmentId: String, note: String, callback: (Boolean, String) -> Unit) {
        repository.saveProgressNote(assignmentId, note, callback)
    }
}
