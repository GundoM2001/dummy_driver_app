package com.example.onboardingapp.domain.usecase

import com.example.onboardingapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(
        firstName: String,
        lastName: String,
        cellNo: String,
        email: String
    ): Flow<Result<Unit>> {
        return repository.updateProfile(firstName, lastName, cellNo, email)
    }
}
