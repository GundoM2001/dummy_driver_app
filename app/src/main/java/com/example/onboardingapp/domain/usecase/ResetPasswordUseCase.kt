package com.example.onboardingapp.domain.usecase

import com.example.onboardingapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ResetPasswordUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(email: String): Flow<Result<Unit>> {
        return repository.sendPasswordReset(email)
    }
}
