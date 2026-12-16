package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.PoliceAssignmentsModel
import com.example.resq.repository.PoliceAssignmentsRepo
import com.example.resq.repository.PoliceAssignmentsRepoImpl

class PoliceAssignmentsViewModel(
    private val repository: PoliceAssignmentsRepo = PoliceAssignmentsRepoImpl()
) : ViewModel() {

    fun getAssignments(callback: (Boolean, PoliceAssignmentsModel, String) -> Unit) {
        repository.getAssignments(callback)
    }

    fun updateResponseStatus(assignmentId: String, newStatus: String, callback: (Boolean, String) -> Unit) {
        repository.updateResponseStatus(assignmentId, newStatus, callback)
    }

    fun saveProgressNote(assignmentId: String, note: String, callback: (Boolean, String) -> Unit) {
        repository.saveProgressNote(assignmentId, note, callback)
    }
}
