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
                val primaryNode = if (model.role.equals("Officer", ignoreCase = true)) NODE_POLICE_OFFICERS else NODE_RESQ_USERS
                val secondaryNode = if (primaryNode == NODE_POLICE_OFFICERS) NODE_RESQ_USERS else NODE_POLICE_OFFICERS
                fetchAndValidateUser(uid, authResult.user?.email ?: trimmedEmail, model.role, primaryNode, secondaryNode, callback)
            }
            .addOnFailureListener { authError ->
                callback(false, mapFirebaseAuthError(authError, "Login failed. Please check your credentials."), null)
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
                                handleFoundSnapshot(secondarySnapshot, secondaryNode, uid, fallbackEmail, selectedRole, callback)
                            } else {
                                auth.signOut()
                                callback(false, "User profile not found in database. Please register an account first.", null)
                            }
                        }
                        .addOnFailureListener { dbError ->
                            auth.signOut()
                            callback(false, "Unable to retrieve user profile: ${mapFirebaseDatabaseError(dbError, "Database read failed")}", null)
                        }
                }
            }
            .addOnFailureListener { dbError ->
                auth.signOut()
                callback(false, "Unable to retrieve user profile: ${mapFirebaseDatabaseError(dbError, "Database read failed")}", null)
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
            sourceNode == NODE_POLICE_OFFICERS || rawRole.equals("Officer", ignoreCase = true) || rawRole.equals("Police Officer", ignoreCase = true) -> "Officer"
            rawRole.equals("Super Admin", ignoreCase = true) || rawRole.equals("SuperAdmin", ignoreCase = true) -> "Super Admin"
            rawRole.equals("Supervisor", ignoreCase = true) -> "Supervisor"
            else -> "Citizen"
        }
        if (normalizedRole != "Super Admin" && !normalizedRole.equals(selectedRole.trim(), ignoreCase = true)) {
            auth.signOut()
            callback(false, "This account is registered as $normalizedRole. Please select the $normalizedRole tab to log in.", null)
            return
        }
        val fullName = snapshot.child("fullName").value?.toString()?.trim().orEmpty()
        val email = snapshot.child("email").value?.toString()?.trim().orEmpty().ifBlank { fallbackEmail }
        val phoneNumber = snapshot.child("phoneNumber").value?.toString()?.trim().orEmpty()
        val profile = ResqUserProfile(uid = uid, fullName = fullName, email = email, phoneNumber = phoneNumber, role = normalizedRole)
        callback(true, "Welcome back, ${fullName.ifBlank { normalizedRole }}!", profile)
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
            .addOnSuccessListener { callback(true, "Reset link sent to $trimmedEmail") }
            .addOnFailureListener { error -> callback(false, mapFirebaseAuthError(error, "Failed to send reset email")) }
    }
}
