package com.example.saporidicasa.data.repository

import com.example.saporidicasa.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import com.example.saporidicasa.data.api.FirebaseClient
import com.google.firebase.firestore.snapshots

class UserRepository {
    private val usersCollection = FirebaseClient.db.collection("users")

    fun getUsersFlow(): Flow<List<User>> {
        return usersCollection.snapshots().map { snapshot ->
            snapshot.toObjects(User::class.java)
        }
    }

    fun getUserFlow(userId: String): Flow<User?> {
        return usersCollection.document(userId).snapshots().map { snapshot ->
            snapshot.toObject(User::class.java)
        }
    }

    // --- NUEVA FUNCIÓN AÑADIDA ---
    suspend fun getUser(userId: String): User? {
        return try {
            usersCollection.document(userId).get().await().toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun addUser(user: User) {
        usersCollection.document(user.id).set(user).await()
    }

    suspend fun updateUser(user: User) {
        usersCollection.document(user.id).set(user).await()
    }
}