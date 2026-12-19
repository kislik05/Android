package com.example.recallapp.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recallapp.domain.repository.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String) {
        authenticate(email, password) { trimmedEmail, pwd ->
            authRepository.signIn(trimmedEmail, pwd)
        }
    }

    fun signUp(email: String, password: String) {
        authenticate(email, password) { trimmedEmail, pwd ->
            authRepository.signUp(trimmedEmail, pwd)
        }
    }

    private fun authenticate(
        email: String,
        password: String,
        action: suspend (String, String) -> String
    ) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email and Password cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val userEmail = action(trimmedEmail, password)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "Success: $userEmail"
                    )
                }
            } catch (e: Throwable) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.toUserMessage()
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }
}

fun Throwable.toUserMessage(): String {
    return when (this) {
        is FirebaseAuthWeakPasswordException -> "Use at least 6 characters."
        is FirebaseAuthInvalidCredentialsException -> "Wrong email or password."
        is FirebaseAuthUserCollisionException -> "This email already has an account."
        is FirebaseNetworkException -> "No connection. Try again."
        else -> message ?: "Something went wrong. Try again."
    }
}
