package com.example.resq.repository

import com.example.resq.model.ResqUiStateStore
import com.example.resq.model.SupervisorDashboardModel
import com.google.firebase.auth.FirebaseAuth

class SupervisorDashboardRepoImpl : SupervisorDashboardRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val database by lazy { getResqDatabase() }
    private val usersRef by lazy { database.getReference(NODE_RESQ_USERS) }
    private val officersRef by lazy { database.getReference(NODE_POLICE_OFFICERS) }

    override fun getSupervisorDashboardData(
        supervisorNameHint: String?,
        callback: (Boolean, SupervisorDashboardModel, String) -> Unit
    ) {
        val localPending = ResqUiStateStore.supervisorVerifications.count { it.status == "Pending" }
        val localApproved = ResqUiStateStore.supervisorVerifications.count { it.status == "Approved" }
        val activeIncidents = ResqUiStateStore.supervisorIncidents.count { it.isActive } + 10
        val unreadCount = ResqUiStateStore.notifications.count { it.isUnread }

        val defaultModel = SupervisorDashboardModel(
            supervisorName = supervisorNameHint?.takeIf { it.isNotBlank() } ?: "Bibek Adhikari",
            stationTitle = "Kathmandu Metropolitan HQ",
            activeEmergenciesCount = activeIncidents,
            pendingVerificationCount = localPending,
            verifiedOfficersCount = localApproved,
            availableOfficersCount = 42,
            unreadNotificationsCount = unreadCount
        )

        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            loadOfficerCounts(defaultModel, callback)
            return
        }

        usersRef.child(uid).get()
            .addOnSuccessListener { snapshot ->
                val storedName = snapshot.child("fullName").value?.toString()?.trim()
                    ?.takeIf { it.isNotBlank() } ?: defaultModel.supervisorName
                val storedStation = snapshot.child("station").value?.toString()?.trim()
                    ?.takeIf { it.isNotBlank() } ?: defaultModel.stationTitle
                loadOfficerCounts(
                    defaultModel.copy(supervisorName = storedName, stationTitle = storedStation),
                    callback
                )
            }
            .addOnFailureListener {
                loadOfficerCounts(defaultModel, callback)
            }
    }

    private fun loadOfficerCounts(
        baseModel: SupervisorDashboardModel,
        callback: (Boolean, SupervisorDashboardModel, String) -> Unit
    ) {
        officersRef.get()
            .addOnSuccessListener { snapshot ->
                var remotePending = 0
                var remoteApproved = 0
                val remoteEmails = mutableSetOf<String>()

                for (child in snapshot.children) {
                    val email = child.child("email").value?.toString()?.trim()?.lowercase().orEmpty()
                    if (email.isNotBlank()) remoteEmails.add(email)

                    val isVerified = child.child("isVerified").getValue(Boolean::class.java) ?: false
                    val statusRaw = child.child("verificationStatus").value?.toString()?.trim().orEmpty()
                    when {
                        statusRaw.equals("Approved", ignoreCase = true) || isVerified -> remoteApproved++
                        statusRaw.equals("Rejected", ignoreCase = true) -> Unit
                        else -> remotePending++
                    }
                }

                val extraLocal = ResqUiStateStore.supervisorVerifications.filter { item ->
                    item.email.isBlank() || item.email.lowercase() !in remoteEmails
                }
                val totalPending = remotePending + extraLocal.count { it.status == "Pending" }
                val totalApproved = remoteApproved + extraLocal.count { it.status == "Approved" }

                callback(
                    true,
                    baseModel.copy(
                        pendingVerificationCount = totalPending,
                        verifiedOfficersCount = totalApproved
                    ),
                    "Supervisor dashboard synced"
                )
            }
            .addOnFailureListener {
                callback(true, baseModel, "Supervisor dashboard loaded")
            }
    }
}
