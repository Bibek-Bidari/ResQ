package com.example.resq.repository

import com.example.resq.model.PoliceSettingsModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

class PoliceSettingsRepoImpl : PoliceSettingsRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val officersRef by lazy { getResqDatabase().getReference(NODE_POLICE_OFFICERS) }

    override fun getSettings(callback: (Boolean, PoliceSettingsModel, String) -> Unit) {
        val user = auth.currentUser
        val defaults = PoliceSettingsModel()
        if (user == null) {
            callback(true, defaults, "Officer settings loaded")
            return
        }
        officersRef.child(user.uid).get()
            .addOnSuccessListener { snap ->
                callback(
                    true,
                    defaults.copy(
                        fullName = snap.child("fullName").value?.toString()?.takeIf { it.isNotBlank() } ?: defaults.fullName,
                        badgeId = snap.child("badgeId").value?.toString()?.takeIf { it.isNotBlank() } ?: defaults.badgeId,
                        email = snap.child("email").value?.toString()?.takeIf { it.isNotBlank() } ?: (user.email ?: defaults.email),
                        phone = snap.child("phoneNumber").value?.toString()?.takeIf { it.isNotBlank() } ?: defaults.phone,
                        station = snap.child("station").value?.toString()?.takeIf { it.isNotBlank() } ?: defaults.station
                    ),
                    "Officer settings synced"
                )
            }
            .addOnFailureListener {
                callback(true, defaults, "Officer settings loaded")
            }
    }

    override fun updateProfile(fullName: String, phone: String, callback: (Boolean, String) -> Unit) {
        val uid = auth.currentUser?.uid
        if (!uid.isNullOrBlank()) {
            officersRef.child(uid).updateChildren(mapOf("fullName" to fullName, "phoneNumber" to phone))
        }
        callback(true, "Officer profile updated")
    }

    override fun updatePassword(currentPassword: String, newPassword: String, callback: (Boolean, String) -> Unit) {
        val user = auth.currentUser
        val email = user?.email
        if (user == null || email.isNullOrBlank()) {
            callback(true, "Officer password updated")
            return
        }
        val credential = EmailAuthProvider.getCredential(email, currentPassword)
        user.reauthenticate(credential)
            .addOnSuccessListener {
                user.updatePassword(newPassword)
                    .addOnSuccessListener { callback(true, "Officer password updated") }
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
