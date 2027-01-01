package com.example.onboardingapp.presentation.updatedetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onboardingapp.domain.repository.AuthRepository
import com.example.onboardingapp.domain.usecase.GetProfileUseCase
import com.example.onboardingapp.domain.usecase.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UpdateDetailsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UpdateDetailsUiState())
    val uiState: StateFlow<UpdateDetailsUiState> = _uiState.asStateFlow()

    init {
        loadCurrentProfile()
    }

    private fun loadCurrentProfile() {
        val uid = authRepository.getCurrentUserUid()
        if (uid != null) {
            viewModelScope.launch {
                getProfileUseCase(uid).collect { profile ->
                    if (profile != null) {
                        _uiState.update {
                            it.copy(
                                firstNameInput = profile.firstName,
                                lastNameInput = profile.lastName,
                                cellNoInput = profile.cellNo,
                                emailInput = profile.email
                            )
                        }
                    }
                }
            }
        }
    }

    fun onFirstNameChange(v: String) = _uiState.update { it.copy(firstNameInput = v, errorMessage = null) }
    fun onLastNameChange(v: String) = _uiState.update { it.copy(lastNameInput = v, errorMessage = null) }
    fun onCellNoChange(v: String) = _uiState.update { it.copy(cellNoInput = v, errorMessage = null) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(emailInput = v, errorMessage = null) }

    fun updateDetails() {
        val state = uiState.value
        val firstName = state.firstNameInput.trim()
        val lastName = state.lastNameInput.trim()
        val cellNo = state.cellNoInput.trim()
        val email = state.emailInput.trim()

        if (firstName.isEmpty() || lastName.isEmpty() || cellNo.isEmpty() || email.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please enter data on all fields") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            updateProfileUseCase(firstName, lastName, cellNo, email).collect { result ->
                result.onSuccess {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }.onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Error: ${e.message}") }
                }
            }
        }
    }
}
