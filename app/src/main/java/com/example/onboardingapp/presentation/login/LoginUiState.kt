package com.example.onboardingapp.presentation.login

data class LoginUiState(
    val emailInput: String = "",
    val passwordInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val showResetDialog: Boolean = false,
    val resetEmailInput: String = "",
    val resetMessage: String? = null
)
