package com.example.resq.repository

import com.example.resq.model.PoliceRegistrationModel
import com.example.resq.model.ResqUiStateStore
import com.example.resq.model.SupervisorOfficerVerificationItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class PoliceRegistrationRepoImpl : PoliceRegistrationRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val database: FirebaseDatabase by lazy { getResqDatabase() }
    private val ref: DatabaseReference by lazy { database.getReference(NODE_POLICE_OFFICERS) }

    override fun registerPoliceOfficer(
        model: PoliceRegistrationModel,
        callback: (Boolean, String) -> Unit,
    ) {
        val trimmedName = model.fullName.trim()
        val trimmedBadge = model.badgeId.trim()
        val trimmedPhone = model.phoneNumber.trim()
        val trimmedEmail = model.email.trim()

        if (trimmedName.isBlank() || trimmedBadge.isBlank() || trimmedPhone.isBlank() ||
            trimmedEmail.isBlank() || model.password.isBlank()
        ) {
            callback(false, "Please fill in all required fields")
            return
        }
        if (!isValidEmailFormat(trimmedEmail)) {
            callback(false, "Please enter a valid official email address")
            return
        }
        if (model.password.length < 6) {
            callback(false, "Password must be at least 6 characters long")
            return
        }
        if (!model.agreedToTerms) {
            callback(false, "You must confirm your credentials and agree to the Terms of Service")
            return
        }

        val pendingUser = auth.currentUser
        if (pendingUser != null && pendingUser.email.equals(trimmedEmail, ignoreCase = true)) {
            ref.child(pendingUser.uid).get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        auth.signOut()
                        callback(false, "An account with this email is already registered. Please log in instead.")
                    } else {
                        saveOfficerRecord(pendingUser, model, trimmedName, trimmedBadge, trimmedPhone, trimmedEmail, callback)
                    }
                }
                .addOnFailureListener {
                    saveOfficerRecord(pendingUser, model, trimmedName, trimmedBadge, trimmedPhone, trimmedEmail, callback)
                }
            return
        }

        auth.createUserWithEmailAndPassword(trimmedEmail, model.password)
            .addOnSuccessListener { authResult ->
                val firebaseUser = authResult.user ?: auth.currentUser
                if (firebaseUser == null) {
                    callback(false, "Registration failed: unable to retrieve user ID.")
                    return@addOnSuccessListener
                }
                saveOfficerRecord(firebaseUser, model, trimmedName, trimmedBadge, trimmedPhone, trimmedEmail, callback)
            }
            .addOnFailureListener { authError ->
                callback(false, mapFirebaseAuthError(authError, "Registration failed. Please try again."))
            }
    }

    private fun saveOfficerRecord(
        firebaseUser: FirebaseUser,
        model: PoliceRegistrationModel,
        trimmedName: String,
        trimmedBadge: String,
        trimmedPhone: String,
        trimmedEmail: String,
        callback: (Boolean, String) -> Unit,
    ) {
        val userId = firebaseUser.uid
        model.id = userId

        val officerData = mapOf(
            "id" to userId,
            "uid" to userId,
            "fullName" to trimmedName,
            "badgeId" to trimmedBadge,
            "rank" to model.rank,
            "policeStation" to model.policeStation,
            "phoneNumber" to trimmedPhone,
            "email" to trimmedEmail,
            "policeIdPhotoUri" to model.policeIdPhotoUri,
            "role" to "Officer",
            "isVerified" to false,
            "verificationStatus" to "Pending",
            "createdAt" to System.currentTimeMillis()
        )

        ref.child(userId).setValue(officerData)
            .addOnSuccessListener {
                ResqUiStateStore.supervisorVerifications.removeAll {
                    it.id == userId || it.email.equals(trimmedEmail, ignoreCase = true)
                }
                ResqUiStateStore.supervisorVerifications.add(
                    0,
                    SupervisorOfficerVerificationItem(
                        id = userId,
                        officerName = "${model.rank} $trimmedName",
                        badgeId = trimmedBadge,
                        rangeOrStation = model.policeStation,
                        appliedDate = "Today",
                        phone = trimmedPhone,
                        email = trimmedEmail,
                        address = model.policeStation,
                        status = "Pending"
                    )
                )
                auth.signOut()
                callback(true, REGISTRATION_SUCCESS_MESSAGE)
            }
            .addOnFailureListener { dbError ->
                rollbackIncompleteAuthUser(auth, firebaseUser, dbError) { recoveryMessage ->
                    callback(false, recoveryMessage)
                }
            }
    }
}
