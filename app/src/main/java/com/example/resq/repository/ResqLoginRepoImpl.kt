package com.example.resq.repository

import com.example.resq.model.ResqLoginModel
import com.example.resq.model.ResqUserProfile
import com.google.firebase.auth.FirebaseAuth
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
                database.getReference(primaryNode).child(uid).get()
                    .addOnSuccessListener { snapshot ->
                        val profile = ResqUserProfile(
                            uid = uid,
                            fullName = snapshot.child("fullName").value?.toString().orEmpty(),
                            email = authResult.user?.email ?: trimmedEmail,
                            role = model.role
                        )
                        callback(true, "Welcome back!", profile)
                    }
            }
            .addOnFailureListener { authError ->
                callback(false, authError.localizedMessage ?: "Login failed.", null)
            }
    }

    override fun forgetPassword(email: String, callback: (Boolean, String) -> Unit) {
        callback(false, "Reset flow initializing")
    }
}
