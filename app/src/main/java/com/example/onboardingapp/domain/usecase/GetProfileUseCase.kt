package com.example.onboardingapp.domain.usecase

import com.example.onboardingapp.domain.model.UserProfile
import com.example.onboardingapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(uid: String): Flow<UserProfile?> {
        return repository.getProfile(uid)
    }
}
