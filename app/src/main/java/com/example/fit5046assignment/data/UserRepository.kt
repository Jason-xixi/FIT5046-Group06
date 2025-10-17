package com.example.fit5046assignment.data

import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

object UserRepository {

    suspend fun updateUserProfile(user: User): Result<User> {
        return try {
            Firebase.firestore.collection("users")
                .document(user.uid)
                .set(user.toFirestoreMap(), SetOptions.merge())
                .await()
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
