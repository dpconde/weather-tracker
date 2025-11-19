package com.dpconde.weathertracker.feature.weeklyforecast

import com.dpconde.weathertracker.core.domain.usecase.GetWeeklyForecastUseCase
import com.dpconde.weathertracker.core.model.DailyForecastTestData
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeeklyForecastViewModelTest {

    private lateinit var getWeeklyForecastUseCase: GetWeeklyForecastUseCase
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getWeeklyForecastUseCase = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should be loading`() = runTest {
        every { getWeeklyForecastUseCase() } returns flowOf(emptyList())

        val viewModel = WeeklyForecastViewModel(getWeeklyForecastUseCase)

        val initialState = viewModel.uiState.value
        assertTrue(initialState.isLoading)
    }

    @Test
    fun `should automatically load data on creation`() = runTest {
        val mockForecastList = DailyForecastTestData.createVariedWeeklyForecast()

        every { getWeeklyForecastUseCase() } returns flowOf(mockForecastList)

        val viewModel = WeeklyForecastViewModel(getWeeklyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(mockForecastList, state.dailyForecastList)
        assertNull(state.errorMessage)

        job.cancel()
    }

    @Test
    fun `should handle empty data correctly`() = runTest {
        every { getWeeklyForecastUseCase() } returns flowOf(emptyList())

        val viewModel = WeeklyForecastViewModel(getWeeklyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.dailyForecastList.isEmpty())
        assertNull(state.errorMessage)

        job.cancel()
    }

    @Test
    fun `should set error message on data loading failure`() = runTest {
        val errorMessage = "Network error"

        every { getWeeklyForecastUseCase() } returns
            kotlinx.coroutines.flow.flow { throw Exception(errorMessage) }

        val viewModel = WeeklyForecastViewModel(getWeeklyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.dailyForecastList.isEmpty())
        assertEquals(errorMessage, state.errorMessage)

        job.cancel()
    }

    @Test
    fun `should set unknown error message on failure with null message`() = runTest {
        every { getWeeklyForecastUseCase() } returns flow { throw RuntimeException() }

        val viewModel = WeeklyForecastViewModel(getWeeklyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.dailyForecastList.isEmpty())
        assertEquals("Unknown error occurred", state.errorMessage)

        job.cancel()
    }

    @Test
    fun `refreshData should trigger refresh on use case`() = runTest {
        every { getWeeklyForecastUseCase() } returns flowOf(emptyList())
        coEvery { getWeeklyForecastUseCase.refresh() } returns Result.success(Unit)

        val viewModel = WeeklyForecastViewModel(getWeeklyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.refreshData()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)

        job.cancel()
    }

    @Test
    fun `refreshData should set error message when result is failure`() = runTest {
        val errorMessage = "Refresh failed"
        val exception = Exception(errorMessage)

        every { getWeeklyForecastUseCase() } returns flowOf(emptyList())
        coEvery { getWeeklyForecastUseCase.refresh() } returns Result.failure(exception)

        val viewModel = WeeklyForecastViewModel(getWeeklyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.refreshData()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(errorMessage, state.errorMessage)

        job.cancel()
    }

    @Test
    fun `refreshData should set default error message when result failure has null message`() = runTest {
        val exception = RuntimeException()

        every { getWeeklyForecastUseCase() } returns flowOf(emptyList())
        coEvery { getWeeklyForecastUseCase.refresh() } returns Result.failure(exception)

        val viewModel = WeeklyForecastViewModel(getWeeklyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.refreshData()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Refresh failed", state.errorMessage)

        job.cancel()
    }

    @Test
    fun `refreshData should handle exceptions during refresh`() = runTest {
        val errorMessage = "Exception during refresh"

        every { getWeeklyForecastUseCase() } returns flowOf(emptyList())
        coEvery { getWeeklyForecastUseCase.refresh() } throws Exception(errorMessage)

        val viewModel = WeeklyForecastViewModel(getWeeklyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.refreshData()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(errorMessage, state.errorMessage)

        job.cancel()
    }

    @Test
    fun `refreshData should set default error message when exception has null message`() = runTest {
        every { getWeeklyForecastUseCase() } returns flowOf(emptyList())
        coEvery { getWeeklyForecastUseCase.refresh() } throws RuntimeException()

        val viewModel = WeeklyForecastViewModel(getWeeklyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.refreshData()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Refresh failed", state.errorMessage)

        job.cancel()
    }

    @Test
    fun `should handle data stream changes correctly`() = runTest {
        // First, set an error state
        every { getWeeklyForecastUseCase() } returns
            kotlinx.coroutines.flow.flow { throw Exception("First error") }

        val viewModel = WeeklyForecastViewModel(getWeeklyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        // Verify error is set
        val errorState = viewModel.uiState.value
        assertEquals("First error", errorState.errorMessage)
        assertTrue(errorState.dailyForecastList.isEmpty())

        job.cancel()
    }

    @Test
    fun `refreshData should clear previous error when starting new refresh`() = runTest {
        every { getWeeklyForecastUseCase() } returns flowOf(emptyList())

        // First, set an error state by calling refreshData that fails
        coEvery { getWeeklyForecastUseCase.refresh() } throws Exception("First error")

        val viewModel = WeeklyForecastViewModel(getWeeklyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.refreshData()
        testDispatcher.scheduler.advanceUntilIdle()

        // Verify error is set
        assertTrue(viewModel.uiState.value.errorMessage != null)

        // Now make a successful refresh
        coEvery { getWeeklyForecastUseCase.refresh() } returns Result.success(Unit)

        viewModel.refreshData()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage) // Error should be cleared

        job.cancel()
    }
}