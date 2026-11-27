package com.example.resq.repository

import com.example.resq.model.SettingsModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SettingsRepoImpl : SettingsRepo {
    private val dbUrl = "https://resq-4afb2-default-rtdb.firebaseio.com"
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val database: FirebaseDatabase by lazy {
        try {
            FirebaseDatabase.getInstance(dbUrl)
        } catch (_: Exception) {
            FirebaseDatabase.getInstance()
        }
    }

    override fun getUserSettings(
        callback: (Boolean, SettingsModel, String) -> Unit,
    ) {
        val currentUser = auth.currentUser
        val uid = currentUser?.uid
        val email = currentUser?.email ?: "Aarav Shrestha"

        if (uid != null) {
            database.getReference("resq_users").child(uid).get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        val name = snapshot.child("fullName").value?.toString() ?: email.substringBefore("@")
                        val phone = snapshot.child("phoneNumber").value?.toString() ?: "+977-9841234567"
                        val model = SettingsModel(
                            userName = name,
                            phoneAndLocation = "$phone · Kathmandu",
                            isVerified = true,
                            isLiveGpsSharingEnabled = true,
                            isEmergencyTrafficAlertsEnabled = true,
                            emergencyContactCount = 2,
                            selectedLanguage = "English"
                        )
                        callback(true, model, "Settings loaded")
                    } else {
                        val defaultModel = SettingsModel(userName = email.substringBefore("@"))
                        callback(true, defaultModel, "Default settings loaded")
                    }
                }
                .addOnFailureListener {
                    val defaultModel = SettingsModel(userName = email.substringBefore("@"))
                    callback(true, defaultModel, "Settings loaded")
                }
        } else {
            callback(true, SettingsModel(), "Default settings loaded")
        }
    }

    override fun updatePassword(
        currentPassword: String,
        newPassword: String,
        callback: (Boolean, String) -> Unit,
    ) {
        val user = auth.currentUser
        if (user == null || user.email.isNullOrBlank()) {
            callback(false, "User session expired. Please log in again.")
            return
        }

        if (currentPassword.isBlank() || newPassword.isBlank()) {
            callback(false, "Please fill in all password fields")
            return
        }

        if (newPassword.length < 6) {
            callback(false, "New password must be at least 6 characters long")
            return
        }

        val credential = EmailAuthProvider.getCredential(user.email!!, currentPassword)
        user.reauthenticate(credential)
            .addOnSuccessListener {
                user.updatePassword(newPassword)
                    .addOnSuccessListener {
                        callback(true, "Password updated successfully!")
                    }
                    .addOnFailureListener { error ->
                        callback(false, error.localizedMessage ?: "Failed to update password")
                    }
            }
            .addOnFailureListener { error ->
                callback(false, error.localizedMessage ?: "Current password is incorrect")
            }
    }

    override fun signOut(callback: (Boolean, String) -> Unit) {
        try {
            auth.signOut()
            callback(true, "Signed out successfully")
        } catch (e: Exception) {
            callback(false, e.localizedMessage ?: "Failed to sign out")
        }
    }
}
