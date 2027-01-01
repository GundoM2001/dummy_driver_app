package com.example.onboardingapp.presentation.dashboard

import com.example.onboardingapp.domain.model.DashboardSummary

data class DashboardUiState(
    val selectedTabIndex: Int = 0,
    val tabs: List<String> = listOf("Volume", "Revenue", "Penalties"),
    val summary: DashboardSummary = DashboardSummary(),
    val isLoading: Boolean = false
)
