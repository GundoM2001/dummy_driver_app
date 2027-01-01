package com.example.onboardingapp.domain.usecase

import com.example.onboardingapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        cellNo: String
    ): Flow<Result<Unit>> {
        return repository.register(email, password, firstName, lastName, cellNo)
    }
}
