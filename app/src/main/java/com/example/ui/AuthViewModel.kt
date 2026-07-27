package com.example.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthUiState(
    val isLoggedIn: Boolean = false,
    val username: String = "",
    val error: String? = null
)

class AuthViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(user: String, pass: String): Boolean {
        return if (user.trim().equals("Nadia", ignoreCase = true) && pass.trim() == "nadia1") {
            _uiState.value = AuthUiState(
                isLoggedIn = true,
                username = "Nadia",
                error = null
            )
            true
        } else {
            _uiState.value = _uiState.value.copy(
                error = "Invalid Username or Password. Hint: Nadia / nadia1"
            )
            false
        }
    }

    fun logout() {
        _uiState.value = AuthUiState(isLoggedIn = false, username = "", error = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
