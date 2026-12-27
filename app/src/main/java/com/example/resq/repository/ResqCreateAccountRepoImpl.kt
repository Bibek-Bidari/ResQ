package com.example.resq.repository

import android.util.Log
import com.example.resq.model.ResqCreateAccountModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DatabaseException
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

internal const val RESQ_DATABASE_URL = "https://resq-4afb2-default-rtdb.firebaseio.com"
internal const val NODE_RESQ_USERS = "resq_users"
internal const val NODE_POLICE_OFFICERS = "police_officers"
internal const val NODE_SUPERVISOR_INVITES = "supervisor_invites"
internal const val NODE_SUPER_ADMIN_ACTIVITIES = "super_admin_activities"
internal const val REGISTRATION_SUCCESS_MESSAGE = "Registration Successful!"

internal fun formatResqDateTime(timestamp: Long): String {
    if (timestamp <= 0L) return "Unknown time"
    val formatter = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
    return formatter.format(java.util.Date(timestamp))
}

internal fun formatResqRelativeTime(timestamp: Long, now: Long = System.currentTimeMillis()): String {
    if (timestamp <= 0L) return "Just now"
    val diffMs = (now - timestamp).coerceAtLeast(0L)
    val minutes = diffMs / 60_000L
    val hours = diffMs / 3_600_000L
    return when {
        minutes < 1L -> "Just now"
        minutes < 60L -> "${minutes}m ago"
        hours < 24L -> "${hours}h ago"
        else -> formatResqDateTime(timestamp)
    }
}

private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

internal fun isValidEmailFormat(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

internal fun getResqDatabase(): FirebaseDatabase {
    return try {
        FirebaseDatabase.getInstance(RESQ_DATABASE_URL)
    } catch (_: Exception) {
        FirebaseDatabase.getInstance()
    }
}

internal fun mapFirebaseAuthError(error: Exception?, fallback: String): String {
    return when (error) {
        is FirebaseAuthWeakPasswordException ->
            "Password is too weak. Please use at least 6 characters."
        is FirebaseAuthInvalidCredentialsException ->
            "Invalid email address or password. Please check your credentials."
        is FirebaseAuthUserCollisionException ->
            "An account with this email is already registered. Please log in instead."
        is FirebaseAuthInvalidUserException ->
            "No account found with this email address."
        is FirebaseNetworkException ->
            "Network error. Please check your internet connection and try again."
        is FirebaseTooManyRequestsException ->
            "Too many attempts. Please wait a moment and try again."
        else -> error?.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
    }
}

internal fun mapFirebaseDatabaseError(error: Exception?, fallback: String): String {
    if (error is FirebaseNetworkException) {
        return "Network error while accessing the database. Please check your connection."
    }
    val message = error?.localizedMessage.orEmpty()
    return when {
        message.contains("permission", ignoreCase = true) ->
            "Database permission denied. Please check your Firebase Realtime Database rules."
        error is DatabaseException && message.isNotBlank() -> message
        message.isNotBlank() -> message
        else -> fallback
    }
}

internal fun rollbackIncompleteAuthUser(
    auth: FirebaseAuth,
    firebaseUser: FirebaseUser,
    dbError: Exception?,
    onComplete: (String) -> Unit,
) {
    val dbReason = mapFirebaseDatabaseError(dbError, "Failed to save user data to database.")
    firebaseUser.delete()
        .addOnSuccessListener {
            auth.signOut()
            onComplete("Registration could not be completed ($dbReason). Please try again.")
        }
        .addOnFailureListener { deleteError ->
            Log.w("ResqAuth", "Rollback delete failed after DB error", deleteError)
            onComplete(
                "Account created in authentication, but saving your profile failed ($dbReason). " +
                    "Please check your connection and tap Create Account again to retry."
            )
        }
}

class ResqCreateAccountRepoImpl : ResqCreateAccountRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val database: FirebaseDatabase by lazy { getResqDatabase() }
    private val ref: DatabaseReference by lazy { database.getReference(NODE_RESQ_USERS) }

    override fun createAccount(
        model: ResqCreateAccountModel,
        callback: (Boolean, String) -> Unit,
    ) {
        val trimmedName = model.fullName.trim()
        val trimmedPhone = model.phoneNumber.trim()
        val trimmedEmail = model.email.trim()
        val role = model.role.trim().ifBlank { "Citizen" }

        if (trimmedName.isBlank() || trimmedPhone.isBlank() || trimmedEmail.isBlank() || model.password.isBlank()) {
            callback(false, "Please fill in all required fields")
            return
        }
        if (!isValidEmailFormat(trimmedEmail)) {
            callback(false, "Please enter a valid email address")
            return
        }
        if (model.password.length < 6) {
            callback(false, "Password must be at least 6 characters long")
            return
        }
        if (!model.agreedToTerms) {
            callback(false, "You must agree to the Terms of Service and Privacy Policy")
            return
        }

        // Recovery path: if a prior registration created Auth but failed to save DB and rollback could not complete offline,
        // allow retrying the DB save when the currently signed-in Auth user matches this email and has no DB record yet.
        val pendingUser = auth.currentUser
        if (pendingUser != null && pendingUser.email.equals(trimmedEmail, ignoreCase = true)) {
            ref.child(pendingUser.uid).get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        auth.signOut()
                        callback(false, "An account with this email is already registered. Please log in instead.")
                    } else {
                        saveUserRecord(pendingUser, model, trimmedName, trimmedPhone, trimmedEmail, role, callback)
                    }
                }
                .addOnFailureListener {
                    saveUserRecord(pendingUser, model, trimmedName, trimmedPhone, trimmedEmail, role, callback)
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
                saveUserRecord(firebaseUser, model, trimmedName, trimmedPhone, trimmedEmail, role, callback)
            }
            .addOnFailureListener { authError ->
                callback(false, mapFirebaseAuthError(authError, "Registration failed. Please try again."))
            }
    }

    private fun saveUserRecord(
        firebaseUser: FirebaseUser,
        model: ResqCreateAccountModel,
        trimmedName: String,
        trimmedPhone: String,
        trimmedEmail: String,
        role: String,
        callback: (Boolean, String) -> Unit,
    ) {
        val userId = firebaseUser.uid
        model.id = userId

        val userData = mapOf(
            "id" to userId,
            "fullName" to trimmedName,
            "phoneNumber" to trimmedPhone,
            "email" to trimmedEmail,
            "role" to role,
            "createdAt" to System.currentTimeMillis()
        )

        ref.child(userId).setValue(userData)
            .addOnSuccessListener {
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
