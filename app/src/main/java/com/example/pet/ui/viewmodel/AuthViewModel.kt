package com.example.pet.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pet.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = repository.signIn(email, password)
            if (result.isSuccess) {
                _authMessage.value = "Успішний вхід"
                onSuccess()
            } else {
                _authMessage.value = result.exceptionOrNull()?.message ?: "Помилка входу"
            }
        }
    }

    fun register(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = repository.signUp(email, password)
            if (result.isSuccess) {
                _authMessage.value = "Акаунт створено"
                onSuccess()
            } else {
                _authMessage.value = result.exceptionOrNull()?.message ?: "Помилка реєстрації"
            }
        }
    }
}