package com.example.onboardingapp.data.repository

import com.example.onboardingapp.domain.model.DashboardSummary
import com.example.onboardingapp.domain.repository.DashboardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class DashboardRepositoryImpl @Inject constructor() : DashboardRepository {
    override fun getDashboardSummary(): Flow<DashboardSummary> {
        return flowOf(
            DashboardSummary(
                revenue = "R1389.20",
                fuelSurcharge = "R120.90",
                expenses = "R0.00",
                penalties = "R0.00",
                totalProfit = "R1 486.80"
            )
        )
    }
}
