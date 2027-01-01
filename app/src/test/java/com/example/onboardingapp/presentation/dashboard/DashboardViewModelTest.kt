package com.example.onboardingapp.presentation.dashboard

import com.example.onboardingapp.data.repository.DashboardRepositoryImpl
import com.example.onboardingapp.domain.usecase.GetDashboardSummaryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: DashboardViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val repository = DashboardRepositoryImpl()
        val useCase = GetDashboardSummaryUseCase(repository)
        viewModel = DashboardViewModel(useCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun selectTab_updatesSelectedTabIndexInState() = runTest {
        assertEquals(0, viewModel.uiState.value.selectedTabIndex)

        viewModel.selectTab(1)
        assertEquals(1, viewModel.uiState.value.selectedTabIndex)

        viewModel.selectTab(2)
        assertEquals(2, viewModel.uiState.value.selectedTabIndex)
    }

    @Test
    fun loadDashboardSummary_populatesStateWithDefaultSummary() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val summary = viewModel.uiState.value.summary
        assertEquals("R1389.20", summary.revenue)
        assertEquals("R120.90", summary.fuelSurcharge)
        assertEquals("R0.00", summary.expenses)
        assertEquals("R0.00", summary.penalties)
        assertEquals("R1 486.80", summary.totalProfit)
    }
}
