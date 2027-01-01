package com.example.onboardingapp.presentation.profile

import com.example.onboardingapp.domain.model.UserProfile

data class ProfileUiState(
    val userProfile: UserProfile = UserProfile(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val showDeleteDialog: Boolean = false,
    val isLoggedOut: Boolean = false,
    val isAccountDeleted: Boolean = false
)
