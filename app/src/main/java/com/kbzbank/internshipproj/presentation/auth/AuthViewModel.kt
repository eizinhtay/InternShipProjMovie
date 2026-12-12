package com.kbzbank.internshipproj.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kbzbank.internshipproj.domain.model.AuthException
import com.kbzbank.internshipproj.domain.model.AuthFailure
import com.kbzbank.internshipproj.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode { Login, Register }

data class AuthUiState(
    val isCheckingSession: Boolean = true,
    val isAuthenticated: Boolean = false,
    val isPreviewMode: Boolean = false,
    val mode: AuthMode = AuthMode.Login,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState(isPreviewMode = !repository.isConfigured))
    val uiState = _uiState.asStateFlow()
    private var isGuestSession = false

    init {
        viewModelScope.launch {
            repository.accessToken.collect { token ->
                _uiState.update {
                    it.copy(isCheckingSession = false, isAuthenticated = isGuestSession || !token.isNullOrBlank())
                }
            }
        }
    }

    fun onAction(action: AuthAction) {
        when (action) {
            is AuthAction.NameChanged -> setName(action.value)
            is AuthAction.EmailChanged -> setEmail(action.value)
            is AuthAction.PasswordChanged -> setPassword(action.value)
            is AuthAction.ModeSelected -> setMode(action.mode)
            AuthAction.Submit -> submit()
            AuthAction.Logout -> logout()
        }
    }

    private fun setMode(mode: AuthMode) {
        _uiState.update { it.copy(mode = mode, error = null, password = "") }
    }

    private fun setName(value: String) { _uiState.update { it.copy(name = value, error = null) } }
    private fun setEmail(value: String) { _uiState.update { it.copy(email = value, error = null) } }
    private fun setPassword(value: String) { _uiState.update { it.copy(password = value, error = null) } }

    private fun submit() {
        val state = _uiState.value
        if (state.isSubmitting) return
        if (state.mode == AuthMode.Login && !repository.isConfigured) {
            isGuestSession = true
            _uiState.update { it.copy(isAuthenticated = true, password = "", error = null) }
            return
        }
        val email = state.email.trim()
        val name = state.name.trim()
        val error = when {
            state.mode == AuthMode.Register && name.isEmpty() -> "Enter your name."
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Enter a valid email address."
            state.password.isEmpty() -> "Enter your password."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                if (state.mode == AuthMode.Login) repository.login(email, state.password)
                else repository.register(name, email, state.password)
                _uiState.update { it.copy(isSubmitting = false, password = "") }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                val message = when ((exception as? AuthException)?.reason) {
                    AuthFailure.InvalidDetails -> "Check your details and try again."
                    AuthFailure.AccountAlreadyExists -> "An account with this email already exists."
                    AuthFailure.ServiceUnavailable -> "Authentication service is unavailable. Try again."
                    AuthFailure.NetworkUnavailable -> "Couldn't connect. Check your connection and try again."
                    AuthFailure.NotConfigured -> "Authentication service is not configured."
                    AuthFailure.MissingAccessToken -> "Authentication service did not return an access token."
                    null -> "Authentication failed. Try again."
                }
                _uiState.update { it.copy(isSubmitting = false, error = message) }
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            repository.logout()
            isGuestSession = false
            _uiState.update {
                it.copy(isAuthenticated = false, password = "", mode = AuthMode.Login, error = null)
            }
        }
    }
}
