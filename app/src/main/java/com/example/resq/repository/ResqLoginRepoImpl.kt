package com.example.resq.repository

import com.example.resq.model.ResqLoginModel
import com.example.resq.model.ResqUserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase

class ResqLoginRepoImpl : ResqLoginRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val database: FirebaseDatabase by lazy { getResqDatabase() }

    override fun login(model: ResqLoginModel, callback: (Boolean, String) -> Unit) {
        loginWithProfile(model) { success, message, _ ->
            callback(success, message)
        }
    }

    override fun loginWithProfile(
        model: ResqLoginModel,
        callback: (Boolean, String, ResqUserProfile?) -> Unit,
    ) {
        val trimmedEmail = model.email.trim()
        if (trimmedEmail.isBlank() || model.password.isBlank()) {
            callback(false, "Please fill in all fields", null)
            return
        }
        if (!isValidEmailFormat(trimmedEmail)) {
            callback(false, "Please enter a valid email address", null)
            return
        }

        auth.signInWithEmailAndPassword(trimmedEmail, model.password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: auth.currentUser?.uid
                if (uid.isNullOrBlank()) {
                    auth.signOut()
                    callback(false, "Authentication failed: unable to retrieve user ID.", null)
                    return@addOnSuccessListener
                }

                val primaryNode = if (model.role.equals("Officer", ignoreCase = true)) {
                    NODE_POLICE_OFFICERS
                } else {
                    NODE_RESQ_USERS
                }
                val secondaryNode = if (primaryNode == NODE_POLICE_OFFICERS) {
                    NODE_RESQ_USERS
                } else {
                    NODE_POLICE_OFFICERS
                }

                fetchAndValidateUser(
                    uid = uid,
                    fallbackEmail = authResult.user?.email ?: trimmedEmail,
                    selectedRole = model.role,
                    primaryNode = primaryNode,
                    secondaryNode = secondaryNode,
                    callback = callback
                )
            }
            .addOnFailureListener { authError ->
                callback(
                    false,
                    mapFirebaseAuthError(authError, "Login failed. Please check your credentials."),
                    null
                )
            }
    }

    private fun fetchAndValidateUser(
        uid: String,
        fallbackEmail: String,
        selectedRole: String,
        primaryNode: String,
        secondaryNode: String,
        callback: (Boolean, String, ResqUserProfile?) -> Unit,
    ) {
        database.getReference(primaryNode).child(uid).get()
            .addOnSuccessListener { primarySnapshot ->
                if (primarySnapshot.exists()) {
                    handleFoundSnapshot(primarySnapshot, primaryNode, uid, fallbackEmail, selectedRole, callback)
                } else {
                    database.getReference(secondaryNode).child(uid).get()
                        .addOnSuccessListener { secondarySnapshot ->
                            if (secondarySnapshot.exists()) {
                                handleFoundSnapshot(
                                    secondarySnapshot,
                                    secondaryNode,
                                    uid,
                                    fallbackEmail,
                                    selectedRole,
                                    callback
                                )
                            } else {
                                auth.signOut()
                                callback(
                                    false,
                                    "User profile not found in database. Please register an account first.",
                                    null
                                )
                            }
                        }
                        .addOnFailureListener { dbError ->
                            auth.signOut()
                            callback(
                                false,
                                "Unable to retrieve user profile: ${mapFirebaseDatabaseError(dbError, "Database read failed")}",
                                null
                            )
                        }
                }
            }
            .addOnFailureListener { dbError ->
                auth.signOut()
                callback(
                    false,
                    "Unable to retrieve user profile: ${mapFirebaseDatabaseError(dbError, "Database read failed")}",
                    null
                )
            }
    }

    private fun handleFoundSnapshot(
        snapshot: DataSnapshot,
        sourceNode: String,
        uid: String,
        fallbackEmail: String,
        selectedRole: String,
        callback: (Boolean, String, ResqUserProfile?) -> Unit,
    ) {
        val rawRole = snapshot.child("role").value?.toString()?.trim().orEmpty()
        val normalizedRole = when {
            sourceNode == NODE_POLICE_OFFICERS ||
                rawRole.equals("Officer", ignoreCase = true) ||
                rawRole.equals("Police Officer", ignoreCase = true) -> "Officer"
            rawRole.equals("Super Admin", ignoreCase = true) ||
                rawRole.equals("SuperAdmin", ignoreCase = true) -> "Super Admin"
            rawRole.equals("Supervisor", ignoreCase = true) -> "Supervisor"
            else -> "Citizen"
        }

        if (normalizedRole != "Super Admin" &&
            !normalizedRole.equals(selectedRole.trim(), ignoreCase = true)
        ) {
            auth.signOut()
            callback(
                false,
                "This account is registered as $normalizedRole. Please select the $normalizedRole tab to log in.",
                null
            )
            return
        }

        val fullName = snapshot.child("fullName").value?.toString()?.trim().orEmpty()
        val email = snapshot.child("email").value?.toString()?.trim().orEmpty().ifBlank { fallbackEmail }
        val phoneNumber = snapshot.child("phoneNumber").value?.toString()?.trim().orEmpty()
        val verificationStatus = snapshot.child("verificationStatus").value?.toString()?.trim().orEmpty()
        val storedVerified = snapshot.child("isVerified").getValue(Boolean::class.java)
        val isVerified = if (normalizedRole == "Officer") {
            storedVerified ?: verificationStatus.equals("Approved", ignoreCase = true)
        } else {
            storedVerified ?: true
        }

        if (normalizedRole == "Officer") {
            val denialMessage = evaluateOfficerVerificationAccess(isVerified, verificationStatus)
            if (denialMessage != null) {
                auth.signOut()
                callback(false, denialMessage, null)
                return
            }
        }

        val profile = ResqUserProfile(
            uid = uid,
            fullName = fullName,
            email = email,
            phoneNumber = phoneNumber,
            role = normalizedRole,
            isVerified = isVerified
        )
        val displayName = fullName.ifBlank { normalizedRole }

        if (normalizedRole == "Supervisor") {
            val now = System.currentTimeMillis()
            val alreadyLoggedIn = snapshot.child("hasLoggedIn").getValue(Boolean::class.java) ?: false
            val station = snapshot.child("station").value?.toString()?.trim().orEmpty()
            database.getReference(sourceNode).child(uid).updateChildren(
                mapOf(
                    "isActive" to true,
                    "hasLoggedIn" to true,
                    "lastLoginAt" to now
                )
            ).addOnCompleteListener {
                if (!alreadyLoggedIn) {
                    val activitiesRef = database.getReference(NODE_SUPER_ADMIN_ACTIVITIES)
                    val actKey = activitiesRef.push().key ?: "ACT-$now"
                    activitiesRef.child(actKey).setValue(
                        mapOf(
                            "id" to actKey,
                            "title" to "Supervisor Activated",
                            "subtitle" to "${fullName.ifBlank { email }} · ${station.ifBlank { "ResQ Command" }}",
                            "category" to "ACTIVATED",
                            "supervisorName" to fullName,
                            "email" to email,
                            "station" to station,
                            "timestamp" to now
                        )
                    )
                }
                callback(true, "Welcome back, $displayName!", profile)
            }
            return
        }

        callback(true, "Welcome back, $displayName!", profile)
    }

    override fun forgetPassword(email: String, callback: (Boolean, String) -> Unit) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank()) {
            callback(false, "Please enter your email address")
            return
        }
        if (!isValidEmailFormat(trimmedEmail)) {
            callback(false, "Please enter a valid email address")
            return
        }

        auth.sendPasswordResetEmail(trimmedEmail)
            .addOnSuccessListener {
                callback(true, "Reset link sent to $trimmedEmail")
            }
            .addOnFailureListener { error ->
                callback(false, mapFirebaseAuthError(error, "Failed to send reset email"))
            }
    }
}

internal const val OFFICER_VERIFICATION_PENDING_MESSAGE =
    "Verification on process, please wait."

internal const val OFFICER_VERIFICATION_REJECTED_MESSAGE =
    "Your officer verification request was rejected. Please contact your supervisor."

internal fun evaluateOfficerVerificationAccess(
    isVerified: Boolean,
    verificationStatus: String = ""
): String? {
    val trimmedStatus = verificationStatus.trim()
    return when {
        trimmedStatus.equals("Rejected", ignoreCase = true) -> OFFICER_VERIFICATION_REJECTED_MESSAGE
        !isVerified || trimmedStatus.equals("Pending", ignoreCase = true) -> OFFICER_VERIFICATION_PENDING_MESSAGE
        else -> null
    }
}
