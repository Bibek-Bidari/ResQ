package com.example.resq.repository

import com.example.resq.model.ResqUiStateStore
import com.example.resq.model.SupervisorOfficerVerificationItem
import com.example.resq.model.SupervisorOfficerVerificationModel

class SupervisorOfficerVerificationRepoImpl : SupervisorOfficerVerificationRepo {
    private val officersRef by lazy { getResqDatabase().getReference(NODE_POLICE_OFFICERS) }

    override fun getApplications(callback: (Boolean, SupervisorOfficerVerificationModel, String) -> Unit) {
        officersRef.get()
            .addOnSuccessListener { snapshot ->
                val remoteItems = mutableListOf<SupervisorOfficerVerificationItem>()
                for (child in snapshot.children) {
                    val uid = child.key.orEmpty()
                    if (uid.isBlank()) continue
                    val fullName = child.child("fullName").value?.toString()?.trim().orEmpty()
                    val rank = child.child("rank").value?.toString()?.trim().orEmpty()
                    val displayName = if (rank.isNotBlank() && !fullName.startsWith(rank)) {
                        "$rank $fullName".trim()
                    } else {
                        fullName.ifBlank { "Police Officer" }
                    }
                    val badgeId = child.child("badgeId").value?.toString()?.trim().orEmpty().ifBlank { "NP-PENDING" }
                    val station = child.child("policeStation").value?.toString()?.trim().orEmpty().ifBlank { "Kathmandu HQ" }
                    val phone = child.child("phoneNumber").value?.toString()?.trim().orEmpty()
                    val email = child.child("email").value?.toString()?.trim().orEmpty()
                    val isVerified = child.child("isVerified").getValue(Boolean::class.java) ?: false
                    val statusRaw = child.child("verificationStatus").value?.toString()?.trim().orEmpty()
                    val resolvedStatus = when {
                        statusRaw.equals("Approved", ignoreCase = true) || isVerified -> "Approved"
                        statusRaw.equals("Rejected", ignoreCase = true) -> "Rejected"
                        else -> "Pending"
                    }

                    remoteItems.add(
                        SupervisorOfficerVerificationItem(
                            id = uid,
                            officerName = displayName,
                            badgeId = badgeId,
                            rangeOrStation = station,
                            appliedDate = "Submitted",
                            phone = phone,
                            email = email,
                            address = station,
                            status = resolvedStatus
                        )
                    )
                }

                // Merge remote RTDB officers first, keeping any local items not yet in RTDB
                val merged = remoteItems.toMutableList()
                for (local in ResqUiStateStore.supervisorVerifications) {
                    val exists = merged.any {
                        it.id == local.id || (local.email.isNotBlank() && it.email.equals(local.email, ignoreCase = true))
                    }
                    if (!exists) {
                        merged.add(local)
                    }
                }
                ResqUiStateStore.supervisorVerifications.clear()
                ResqUiStateStore.supervisorVerifications.addAll(merged)
                emitApplications(merged, "Verification queue synced", callback)
            }
            .addOnFailureListener {
                emitApplications(ResqUiStateStore.supervisorVerifications.toList(), "Verification queue loaded", callback)
            }
    }

    override fun updateOfficerStatus(
        applicationId: String,
        newStatus: String,
        callback: (Boolean, String) -> Unit
    ) {
        val items = ResqUiStateStore.supervisorVerifications
        val idx = items.indexOfFirst { it.id == applicationId }
        val targetName = if (idx >= 0) items[idx].officerName else "Officer"

        val approved = newStatus.equals("Approved", ignoreCase = true)
        val updates = mapOf<String, Any>(
            "isVerified" to approved,
            "verificationStatus" to newStatus,
            "verifiedAt" to System.currentTimeMillis()
        )
        val actionVerb = if (approved) "Approved for login & dispatch" else "Rejected"

        // Persist decision in Firebase RTDB if this application corresponds to a real officer UID
        if (!applicationId.startsWith("VER-")) {
            officersRef.child(applicationId).updateChildren(updates)
                .addOnSuccessListener {
                    if (idx >= 0) {
                        items[idx] = items[idx].copy(status = newStatus)
                    }
                    callback(true, "$targetName $actionVerb")
                }
                .addOnFailureListener { err ->
                    callback(false, mapFirebaseDatabaseError(err, "Failed to update verification status"))
                }
        } else {
            if (idx >= 0) {
                items[idx] = items[idx].copy(status = newStatus)
            }
            callback(true, "$targetName $actionVerb")
        }
    }

    private fun emitApplications(
        items: List<SupervisorOfficerVerificationItem>,
        msg: String,
        callback: (Boolean, SupervisorOfficerVerificationModel, String) -> Unit
    ) {
        callback(
            true,
            SupervisorOfficerVerificationModel(
                applications = items,
                pendingCount = items.count { it.status == "Pending" },
                approvedCount = items.count { it.status == "Approved" },
                rejectedCount = items.count { it.status == "Rejected" }
            ),
            msg
        )
    }
}
