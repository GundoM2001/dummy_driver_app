package com.example.onboardingapp.presentation.updatedetails

data class UpdateDetailsUiState(
    val firstNameInput: String = "",
    val lastNameInput: String = "",
    val cellNoInput: String = "",
    val emailInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)
