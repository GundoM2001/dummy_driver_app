package com.example.onboardingapp.domain.usecase

import com.example.onboardingapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(email: String, password: String): Flow<Result<Unit>> {
        return repository.login(email, password)
    }
}
