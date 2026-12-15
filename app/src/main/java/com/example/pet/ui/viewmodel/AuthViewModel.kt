package com.example.pet.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pet.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository()
    private val prefs = application.getSharedPreferences("pet_session_prefs", Context.MODE_PRIVATE)

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage

    fun isUserLoggedIn(): Boolean {
        return repository.getCurrentUser() != null
    }

    fun getCurrentUser(): FirebaseUser? {
        return repository.getCurrentUser()
    }

    fun getCurrentUserEmail(): String? {
        return repository.getCurrentUser()?.email
    }

    fun getCurrentUserId(): String? {
        return repository.getCurrentUser()?.uid
    }

    fun getSavedLastScreen(): String? {
        val uid = getCurrentUserId() ?: return null
        return prefs.getString("last_screen_$uid", null)
    }

    fun saveLastScreen(screenName: String) {
        val uid = getCurrentUserId() ?: return
        prefs.edit().putString("last_screen_$uid", screenName).apply()
    }

    fun clearSessionState() {
        val uid = getCurrentUserId()
        if (uid != null) {
            prefs.edit().remove("last_screen_$uid").apply()
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val cleanEmail = email.trim()
            val result = repository.signIn(cleanEmail, password)
            if (result.isSuccess) {
                _authMessage.value = "Успішний вхід"
                onSuccess()
            } else {
                val err = result.exceptionOrNull()?.localizedMessage ?: "Помилка входу"
                _authMessage.value = err
            }
        }
    }

    fun register(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val cleanEmail = email.trim()
            val result = repository.signUp(cleanEmail, password)
            if (result.isSuccess) {
                _authMessage.value = "Акаунт створено"
                onSuccess()
            } else {
                val err = result.exceptionOrNull()?.localizedMessage ?: "Помилка реєстрації"
                _authMessage.value = err
            }
        }
    }

    fun resetPassword(email: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val cleanEmail = email.trim()
            val result = repository.sendPasswordResetEmail(cleanEmail)
            if (result.isSuccess) {
                onResult(true, "Лист для відновлення пароля надіслано на вашу електронну пошту.")
            } else {
                val err = result.exceptionOrNull()?.localizedMessage ?: "Помилка відновлення пароля"
                onResult(false, err)
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        clearSessionState()
        repository.signOut()
        _authMessage.value = null
        onLoggedOut()
    }

    fun clearAuthMessage() {
        _authMessage.value = null
    }
}
