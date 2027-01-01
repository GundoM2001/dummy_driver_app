package com.example.onboardingapp.domain.repository

import com.example.onboardingapp.domain.model.DashboardSummary
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {
    fun getDashboardSummary(): Flow<DashboardSummary>
}
