package com.example.onboardingapp.presentation.register

data class RegisterUiState(
    val firstNameInput: String = "",
    val lastNameInput: String = "",
    val cellNoInput: String = "",
    val emailInput: String = "",
    val passwordInput: String = "",
    val confirmPasswordInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)
