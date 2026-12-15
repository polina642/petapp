package com.example.pet.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    companion object {
        private const val TAG = "AuthRepository"
    }

    // Перевірка, чи користувач вже увійшов у систему
    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    // Вхід через Email та пароль
    suspend fun signIn(email: String, password: String): Result<FirebaseUser?> {
        val cleanEmail = email.trim()
        return try {
            val result = auth.signInWithEmailAndPassword(cleanEmail, password).await()
            Result.success(result.user)
        } catch (e: FirebaseAuthException) {
            Log.e(TAG, "Error signing in: ${e.errorCode} - ${e.message}", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Error signing in", e)
            Result.failure(e)
        }
    }

    // Реєстрація нового користувача
    suspend fun signUp(email: String, password: String): Result<FirebaseUser?> {
        val cleanEmail = email.trim()
        return try {
            val result = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            Result.success(result.user)
        } catch (e: FirebaseAuthException) {
            Log.e(TAG, "Error signing up: ${e.errorCode} - ${e.message}", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Error signing up", e)
            Result.failure(e)
        }
    }

    // Відновлення пароля через Email
    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        val cleanEmail = email.trim()
        return try {
            auth.sendPasswordResetEmail(cleanEmail).await()
            Result.success(Unit)
        } catch (e: FirebaseAuthException) {
            Log.e(TAG, "Error sending password reset email: ${e.errorCode} - ${e.message}", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Error sending password reset email", e)
            Result.failure(e)
        }
    }

    // Вихід з акаунту
    fun signOut() {
        try {
            auth.signOut()
        } catch (e: Exception) {
            Log.e(TAG, "Error signing out", e)
        }
    }
}
