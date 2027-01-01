package com.example.onboardingapp.domain.usecase

import com.example.onboardingapp.data.repository.DashboardRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetDashboardSummaryUseCaseTest {

    private lateinit var useCase: GetDashboardSummaryUseCase
    private lateinit var repository: DashboardRepositoryImpl

    @Before
    fun setUp() {
        repository = DashboardRepositoryImpl()
        useCase = GetDashboardSummaryUseCase(repository)
    }

    @Test
    fun `getDashboardSummary returns expected default financial summary`() = runTest {
        val result = useCase().first()
        assertEquals("R1389.20", result.revenue)
        assertEquals("R120.90", result.fuelSurcharge)
        assertEquals("R0.00", result.expenses)
        assertEquals("R0.00", result.penalties)
        assertEquals("R1 486.80", result.totalProfit)
    }
}
