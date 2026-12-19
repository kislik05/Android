package com.example.recallapp.data.repository

import com.example.recallapp.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {
    override val currentUserId: String?
        get() = firebaseAuth.currentUser?.uid

    override suspend fun signIn(email: String, password: String): String {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        syncFcmToken(result.user?.uid)
        return result.user?.email ?: email
    }

    override suspend fun signUp(email: String, password: String): String {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        syncFcmToken(result.user?.uid)
        return result.user?.email ?: email
    }

    override fun signOut() {
        firebaseAuth.signOut()
    }

    private suspend fun syncFcmToken(uid: String?) {
        if (uid == null) return
        try {
            val token = FirebaseMessaging.getInstance().token.await()
            firestore.collection("users").document(uid)
                .set(mapOf("fcmToken" to token), SetOptions.merge())
                .await()
        } catch (_: Exception) {
            // Ignore FCM token retrieval errors if offline/emulator
        }
    }
}
