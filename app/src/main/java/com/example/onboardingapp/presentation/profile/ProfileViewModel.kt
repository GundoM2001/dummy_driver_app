package com.example.onboardingapp.presentation.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onboardingapp.domain.repository.AuthRepository
import com.example.onboardingapp.domain.usecase.GetProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getProfileUseCase: GetProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        val uid = authRepository.getCurrentUserUid()
        if (uid != null) {
            viewModelScope.launch {
                getProfileUseCase(uid).collect { profile ->
                    if (profile != null) {
                        _uiState.update { it.copy(userProfile = profile) }
                    }
                }
            }
        } else {
            _uiState.update { it.copy(isLoggedOut = true) }
        }
    }

    fun uploadProfilePicture(uri: Uri) {
        viewModelScope.launch {
            authRepository.uploadProfilePicture(uri).collect { result ->
                result.onSuccess { photoUrl ->
                    _uiState.update { it.copy(userProfile = it.userProfile.copy(photoUrl = photoUrl)) }
                }.onFailure { e ->
                    _uiState.update { it.copy(errorMessage = "Error: ${e.message}") }
                }
            }
        }
    }

    fun toggleDeleteDialog(show: Boolean) {
        _uiState.update { it.copy(showDeleteDialog = show) }
    }

    fun logout() {
        authRepository.logout()
        _uiState.update { it.copy(isLoggedOut = true) }
    }

    fun deleteAccount() {
        _uiState.update { it.copy(showDeleteDialog = false, isLoading = true) }
        viewModelScope.launch {
            authRepository.deleteAccount().collect { result ->
                result.onSuccess {
                    _uiState.update { it.copy(isLoading = false, isAccountDeleted = true, isLoggedOut = true) }
                }.onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Error: ${e.message}") }
                }
            }
        }
    }
}
