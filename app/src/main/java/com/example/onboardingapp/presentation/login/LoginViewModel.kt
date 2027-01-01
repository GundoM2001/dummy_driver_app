package com.example.onboardingapp.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onboardingapp.domain.usecase.LoginUseCase
import com.example.onboardingapp.domain.usecase.ResetPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(emailInput = email, errorMessage = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(passwordInput = password, errorMessage = null) }
    }

    fun onResetEmailChanged(email: String) {
        _uiState.update { it.copy(resetEmailInput = email) }
    }

    fun toggleResetDialog(show: Boolean) {
        _uiState.update { it.copy(showResetDialog = show, resetMessage = null) }
    }

    fun login() {
        val email = uiState.value.emailInput.trim()
        val password = uiState.value.passwordInput.trim()

        if (email.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please enter your email address") }
            return
        }
        if (password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please enter your password") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            loginUseCase(email, password).collect { result ->
                result.onSuccess {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }.onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Login failed") }
                }
            }
        }
    }

    fun sendPasswordReset() {
        val email = uiState.value.resetEmailInput.trim()
        if (email.isEmpty()) {
            _uiState.update { it.copy(resetMessage = "Please enter your email address") }
            return
        }

        viewModelScope.launch {
            resetPasswordUseCase(email).collect { result ->
                result.onSuccess {
                    _uiState.update { it.copy(showResetDialog = false, resetMessage = "Link sent to your email") }
                }.onFailure { e ->
                    _uiState.update { it.copy(resetMessage = "Error! ${e.message}") }
                }
            }
        }
    }
}
