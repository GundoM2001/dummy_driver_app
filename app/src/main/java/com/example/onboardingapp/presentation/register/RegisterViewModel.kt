package com.example.onboardingapp.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onboardingapp.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFirstNameChange(v: String) = _uiState.update { it.copy(firstNameInput = v, errorMessage = null) }
    fun onLastNameChange(v: String) = _uiState.update { it.copy(lastNameInput = v, errorMessage = null) }
    fun onCellNoChange(v: String) = _uiState.update { it.copy(cellNoInput = v, errorMessage = null) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(emailInput = v, errorMessage = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(passwordInput = v, errorMessage = null) }
    fun onConfirmPasswordChange(v: String) = _uiState.update { it.copy(confirmPasswordInput = v, errorMessage = null) }

    fun register() {
        val state = uiState.value
        val firstName = state.firstNameInput.trim()
        val lastName = state.lastNameInput.trim()
        val cellNo = state.cellNoInput.trim()
        val email = state.emailInput.trim()
        val password = state.passwordInput.trim()
        val confirmPassword = state.confirmPasswordInput.trim()

        if (!isEmailValid(email)) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email address") }
            return
        }

        if (!isValidPassword(password)) {
            _uiState.update { it.copy(errorMessage = "Invalid password") }
            return
        }

        if (email.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please enter your email address") }
            return
        }
        if (password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please choose your password") }
            return
        }
        if (confirmPassword.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please confirm your password") }
            return
        }
        if (password != confirmPassword) {
            _uiState.update { it.copy(errorMessage = "The two passwords do not match") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            registerUseCase(email, password, firstName, lastName, cellNo).collect { result ->
                result.onSuccess {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }.onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Registration failed") }
                }
            }
        }
    }

    private fun isEmailValid(email: String): Boolean {
        val emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
        return email.matches(emailPattern.toRegex())
    }

    private fun isValidPassword(password: String): Boolean {
        val passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$"
        return password.matches(passwordPattern.toRegex())
    }
}
