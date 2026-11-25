package com.example.resq.repository

import com.example.resq.model.ResqRegistrationModel
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import java.util.UUID

class ResqRegistrationRepoImpl : ResqRegistrationRepo {
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    private val ref: DatabaseReference = database.getReference("resq_users")

    override fun registerUser(
        model: ResqRegistrationModel,
        callback: (Boolean, String) -> Unit
    ) {
        val userId = ref.push().key ?: UUID.randomUUID().toString()
        model.id = userId
        ref.child(userId).setValue(model)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "User registered successfully")
                } else {
                    callback(false, task.exception?.message ?: "Registration failed")
                }
            }
    }

    override fun getUserRegistration(
        id: String,
        callback: (Boolean, String, ResqRegistrationModel?) -> Unit
    ) {
        ref.child(id).get().addOnSuccessListener { snapshot ->
            val model = snapshot.getValue(ResqRegistrationModel::class.java)
            if (model != null) {
                callback(true, "User fetched successfully", model)
            } else {
                callback(false, "User not found", null)
            }
        }.addOnFailureListener { e ->
            callback(false, e.message ?: "Failed to fetch user", null)
        }
    }

    override fun getAllUserRegistrations(
        callback: (Boolean, String, List<ResqRegistrationModel>?) -> Unit
    ) {
        ref.get().addOnSuccessListener { snapshot ->
            val list = mutableListOf<ResqRegistrationModel>()
            for (child in snapshot.children) {
                val model = child.getValue(ResqRegistrationModel::class.java)
                if (model != null) {
                    list.add(model)
                }
            }
            callback(true, "Users fetched successfully", list)
        }.addOnFailureListener { e ->
            callback(false, e.message ?: "Failed to fetch users", null)
        }
    }

    override fun updateUserRegistration(
        id: String,
        model: ResqRegistrationModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).setValue(model).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                callback(true, "User updated successfully")
            } else {
                callback(false, task.exception?.message ?: "Update failed")
            }
        }
    }

    override fun deleteUserRegistration(
        id: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                callback(true, "User deleted successfully")
            } else {
                callback(false, task.exception?.message ?: "Deletion failed")
            }
        }
    }
}
