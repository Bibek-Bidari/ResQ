package com.example.resq.repository

import com.example.resq.model.DashboardModel
import com.example.resq.model.EmergencyServiceItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class DashboardRepoImpl : DashboardRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val database: FirebaseDatabase by lazy { getResqDatabase() }
    private val servicesRef: DatabaseReference by lazy { database.getReference("emergency_services") }

    private var activeUserRef: DatabaseReference? = null
    private var activeUserListener: ValueEventListener? = null
    private var activeServicesListener: ValueEventListener? = null

    private val defaultServices = listOf(
        EmergencyServiceItem(
            id = "1",
            title = "District Police Office",
            distanceKm = 2.1,
            type = "Police",
            actionText = "Get Directions >"
        ),
        EmergencyServiceItem(
            id = "2",
            title = "Nearby Ambulance",
            distanceKm = 1.8,
            type = "Ambulance",
            actionText = "Request Now >"
        )
    )

    override fun getDashboardData(
        callback: (Boolean, DashboardModel, String) -> Unit,
    ) {
        observeDashboardData(roleHint = null, callback = callback)
    }

    override fun observeDashboardData(
        roleHint: String?,
        callback: (Boolean, DashboardModel, String) -> Unit,
    ) {
        clearListeners()

        val currentUser = auth.currentUser
        if (currentUser == null) {
            val fallbackModel = DashboardModel(
                userName = "Citizen",
                userRole = roleHint?.takeIf { it.isNotBlank() } ?: "Citizen",
                userEmail = "",
                notificationCount = 3,
                emergencyPhone = "100",
                nearbyServices = defaultServices
            )
            callback(false, fallbackModel, "No authenticated user session")
            return
        }

        val uid = currentUser.uid
        val fallbackEmail = currentUser.email.orEmpty()
        val fallbackName = fallbackEmail.substringBefore("@").ifBlank { "Citizen" }
        var latestServices = defaultServices
        var latestName = fallbackName
        var latestRole = roleHint?.takeIf { it.isNotBlank() } ?: "Citizen"
        var latestEmail = fallbackEmail

        fun emitUpdate(statusMessage: String = "Dashboard data synchronized") {
            callback(
                true,
                DashboardModel(
                    userName = latestName,
                    userRole = latestRole,
                    userEmail = latestEmail,
                    notificationCount = 3,
                    emergencyPhone = "100",
                    nearbyServices = latestServices
                ),
                statusMessage
            )
        }

        val primaryNode = if (roleHint.equals("Officer", ignoreCase = true)) {
            NODE_POLICE_OFFICERS
        } else {
            NODE_RESQ_USERS
        }
        val secondaryNode = if (primaryNode == NODE_POLICE_OFFICERS) {
            NODE_RESQ_USERS
        } else {
            NODE_POLICE_OFFICERS
        }

        fun attachUserListener(nodeName: String, allowFallbackToSecondary: Boolean) {
            activeUserListener?.let { listener -> activeUserRef?.removeEventListener(listener) }
            val userRef = database.getReference(nodeName).child(uid)
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) {
                        if (allowFallbackToSecondary) {
                            attachUserListener(secondaryNode, allowFallbackToSecondary = false)
                        } else {
                            emitUpdate("User profile not found in database")
                        }
                        return
                    }

                    latestName = snapshot.child("fullName").value?.toString()?.trim()
                        ?.takeIf { it.isNotBlank() } ?: fallbackName
                    latestEmail = snapshot.child("email").value?.toString()?.trim()
                        ?.takeIf { it.isNotBlank() } ?: fallbackEmail
                    val storedRole = snapshot.child("role").value?.toString()?.trim().orEmpty()
                    latestRole = when {
                        nodeName == NODE_POLICE_OFFICERS ||
                            storedRole.equals("Officer", ignoreCase = true) ||
                            storedRole.equals("Police Officer", ignoreCase = true) -> "Officer"
                        storedRole.equals("Supervisor", ignoreCase = true) -> "Supervisor"
                        storedRole.isNotBlank() -> storedRole
                        else -> "Citizen"
                    }
                    emitUpdate()
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(
                        false,
                        DashboardModel(
                            userName = latestName,
                            userRole = latestRole,
                            userEmail = latestEmail,
                            notificationCount = 3,
                            emergencyPhone = "100",
                            nearbyServices = latestServices
                        ),
                        mapFirebaseDatabaseError(error.toException(), "Failed to sync user profile")
                    )
                }
            }
            activeUserRef = userRef
            activeUserListener = listener
            userRef.addValueEventListener(listener)
        }

        attachUserListener(primaryNode, allowFallbackToSecondary = true)

        val servicesListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists() && snapshot.childrenCount > 0) {
                    val syncedServices = snapshot.children.mapNotNull { child ->
                        child.getValue(EmergencyServiceItem::class.java)
                    }
                    if (syncedServices.isNotEmpty()) {
                        latestServices = syncedServices
                        emitUpdate()
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Keep default services if emergency_services node is restricted or unavailable
            }
        }
        activeServicesListener = servicesListener
        servicesRef.addValueEventListener(servicesListener)
    }

    override fun clearListeners() {
        activeUserListener?.let { listener -> activeUserRef?.removeEventListener(listener) }
        activeUserListener = null
        activeUserRef = null

        activeServicesListener?.let { listener -> servicesRef.removeEventListener(listener) }
        activeServicesListener = null
    }

    override fun signOut() {
        clearListeners()
        auth.signOut()
    }
}
