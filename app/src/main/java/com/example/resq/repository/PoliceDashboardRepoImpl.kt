package com.example.resq.repository

import com.example.resq.model.PoliceDashboardModel
import com.example.resq.model.ResqUiStateStore
import com.google.firebase.auth.FirebaseAuth

class PoliceDashboardRepoImpl : PoliceDashboardRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val officersRef by lazy { getResqDatabase().getReference(NODE_POLICE_OFFICERS) }

    override fun getPoliceDashboardData(
        officerNameHint: String?,
        callback: (Boolean, PoliceDashboardModel, String) -> Unit
    ) {
        val assignments = ResqUiStateStore.policeAssignments
        val pendingList = assignments.filter { it.status == "PENDING" }
        val activeList = assignments.filter {
            it.status == "ACCEPTED" || it.status == "ON THE WAY" || it.status == "ARRIVED"
        }
        val resolvedCount = assignments.count { it.status == "RESOLVED" } + 6

        val baseModel = PoliceDashboardModel(
            officerName = officerNameHint?.takeIf { it.isNotBlank() } ?: "SI Bikram Thapa",
            badgeId = "NP-2041",
            unitCode = "Unit Ktm-04",
            onDuty = ResqUiStateStore.officerOnDuty.value,
            pendingAssignmentsCount = pendingList.size,
            activeResponseCount = activeList.size,
            resolvedTodayCount = resolvedCount,
            avgEtaText = "4m",
            incomingAssignment = pendingList.firstOrNull(),
            activeAssignment = activeList.firstOrNull()
        )

        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            callback(true, baseModel, "Police dashboard loaded")
            return
        }

        officersRef.child(uid).get()
            .addOnSuccessListener { snap ->
                val fullName = snap.child("fullName").value?.toString()?.trim()
                    ?.takeIf { it.isNotBlank() } ?: baseModel.officerName
                val badge = snap.child("badgeId").value?.toString()?.trim()
                    ?.takeIf { it.isNotBlank() } ?: baseModel.badgeId
                callback(
                    true,
                    baseModel.copy(officerName = fullName, badgeId = badge),
                    "Police dashboard synced"
                )
            }
            .addOnFailureListener {
                callback(true, baseModel, "Police dashboard loaded")
            }
    }

    override fun setOnDutyStatus(onDuty: Boolean, callback: (Boolean, String) -> Unit) {
        ResqUiStateStore.officerOnDuty.value = onDuty
        val uid = auth.currentUser?.uid
        if (!uid.isNullOrBlank()) {
            officersRef.child(uid).child("onDuty").setValue(onDuty)
        }
        callback(true, if (onDuty) "You are now On Duty" else "You are now Off Duty")
    }

    override fun acceptIncomingAssignment(assignmentId: String, callback: (Boolean, String) -> Unit) {
        val list = ResqUiStateStore.policeAssignments
        val idx = list.indexOfFirst { it.assignmentId == assignmentId }
        if (idx >= 0) {
            list[idx] = list[idx].copy(status = "ON THE WAY")
            callback(true, "Accepted $assignmentId")
        } else {
            callback(false, "Assignment no longer available")
        }
    }

    override fun declineIncomingAssignment(assignmentId: String, callback: (Boolean, String) -> Unit) {
        val removed = ResqUiStateStore.policeAssignments.removeAll { it.assignmentId == assignmentId }
        if (removed) {
            callback(true, "Declined — re-dispatching to next unit")
        } else {
            callback(false, "Assignment not found")
        }
    }
}
