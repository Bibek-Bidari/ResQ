package com.example.resq.repository

import com.example.resq.model.ResqUiStateStore
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction

/**
 * Atomic Firebase RTDB primary assignment claim using runTransaction to prevent
 * two police officers claiming the same incident simultaneously (S5-T06).
 */
object DispatchTransactionManager {

    fun claimPrimaryAssignment(
        assignmentId: String,
        officerUid: String,
        officerName: String,
        callback: (Boolean, String) -> Unit
    ) {
        if (assignmentId.isBlank() || officerUid.isBlank()) {
            callback(false, "Assignment ID and Officer UID are required")
            return
        }

        val list = ResqUiStateStore.policeAssignments
        val localIdx = list.indexOfFirst { it.assignmentId == assignmentId }
        if (localIdx >= 0 && list[localIdx].status != "PENDING") {
            callback(false, "Assignment $assignmentId was already claimed")
            return
        }

        val safeKey = assignmentId.replace("#", "")
        val nodeRef = runCatching {
            FirebaseDatabase.getInstance(RESQ_DATABASE_URL)
                .getReference("police_assignments")
                .child(safeKey)
        }.getOrElse {
            FirebaseDatabase.getInstance().getReference("police_assignments").child(safeKey)
        }

        nodeRef.runTransaction(object : Transaction.Handler {
            override fun doTransaction(currentData: MutableData): Transaction.Result {
                val currentStatus = currentData.child("status").getValue(String::class.java) ?: "PENDING"
                val claimedBy = currentData.child("primaryOfficerUid").getValue(String::class.java).orEmpty()
                if (currentStatus != "PENDING" && claimedBy.isNotBlank() && claimedBy != officerUid) {
                    return Transaction.abort()
                }
                currentData.child("status").value = "ACCEPTED"
                currentData.child("primaryOfficerUid").value = officerUid
                currentData.child("primaryOfficerName").value = officerName
                currentData.child("acceptedAt").value = System.currentTimeMillis()
                return Transaction.success(currentData)
            }

            override fun onComplete(
                error: DatabaseError?,
                committed: Boolean,
                currentData: DataSnapshot?
            ) {
                if (error != null) {
                    callback(false, mapFirebaseDatabaseError(error.toException(), "Failed to claim assignment"))
                    return
                }
                if (!committed) {
                    callback(false, "Assignment already accepted by another unit")
                    return
                }
                if (localIdx >= 0) {
                    list[localIdx] = list[localIdx].copy(status = "ACCEPTED")
                }
                callback(true, "Assignment $assignmentId claimed cleanly")
            }
        })
    }
}
