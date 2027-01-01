package com.example.onboardingapp.domain.usecase

import com.example.onboardingapp.domain.model.DashboardSummary
import com.example.onboardingapp.domain.repository.DashboardRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDashboardSummaryUseCase @Inject constructor(
    private val repository: DashboardRepository
) {
    operator fun invoke(): Flow<DashboardSummary> {
        return repository.getDashboardSummary()
    }
}
