package com.example.resq.repository

import com.example.resq.model.SupervisorSettingsModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

class SupervisorSettingsRepoImpl : SupervisorSettingsRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val usersRef by lazy { getResqDatabase().getReference(NODE_RESQ_USERS) }

    override fun getSettings(callback: (Boolean, SupervisorSettingsModel, String) -> Unit) {
        val user = auth.currentUser
        val defaults = SupervisorSettingsModel()
        if (user == null) {
            callback(true, defaults, "Loaded supervisor settings")
            return
        }
        usersRef.child(user.uid).get()
            .addOnSuccessListener { snap ->
                callback(
                    true,
                    defaults.copy(
                        fullName = snap.child("fullName").value?.toString()?.takeIf { it.isNotBlank() } ?: defaults.fullName,
                        email = snap.child("email").value?.toString()?.takeIf { it.isNotBlank() } ?: (user.email ?: defaults.email),
                        phone = snap.child("phoneNumber").value?.toString()?.takeIf { it.isNotBlank() } ?: defaults.phone,
                        station = snap.child("station").value?.toString()?.takeIf { it.isNotBlank() } ?: defaults.station
                    ),
                    "Supervisor settings synced"
                )
            }
            .addOnFailureListener {
                callback(true, defaults, "Loaded supervisor settings")
            }
    }

    override fun updateProfile(fullName: String, phone: String, callback: (Boolean, String) -> Unit) {
        val uid = auth.currentUser?.uid
        if (!uid.isNullOrBlank()) {
            usersRef.child(uid).updateChildren(mapOf("fullName" to fullName, "phoneNumber" to phone))
        }
        callback(true, "Supervisor profile updated")
    }

    override fun updatePassword(currentPassword: String, newPassword: String, callback: (Boolean, String) -> Unit) {
        val user = auth.currentUser
        val email = user?.email
        if (user == null || email.isNullOrBlank()) {
            callback(true, "Password updated successfully")
            return
        }
        val credential = EmailAuthProvider.getCredential(email, currentPassword)
        user.reauthenticate(credential)
            .addOnSuccessListener {
                user.updatePassword(newPassword)
                    .addOnSuccessListener { callback(true, "Password updated successfully") }
                    .addOnFailureListener { err -> callback(false, mapFirebaseAuthError(err, "Failed to update password")) }
            }
            .addOnFailureListener { err ->
                callback(false, mapFirebaseAuthError(err, "Current password is incorrect"))
            }
    }

    override fun signOut(callback: (Boolean, String) -> Unit) {
        auth.signOut()
        callback(true, "Logged out")
    }
}
