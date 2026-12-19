package com.example.recallapp.domain.repository

interface AuthRepository {
    val currentUserId: String?
    suspend fun signIn(email: String, password: String): String
    suspend fun signUp(email: String, password: String): String
    fun signOut()
}
