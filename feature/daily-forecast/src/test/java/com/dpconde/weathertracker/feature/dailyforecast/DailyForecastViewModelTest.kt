package com.dpconde.weathertracker.feature.dailyforecast

import androidx.lifecycle.SavedStateHandle
import com.dpconde.weathertracker.core.domain.usecase.GetDailyForecastUseCase
import com.dpconde.weathertracker.core.model.DailyForecastTestData
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class DailyForecastViewModelTest {

    private lateinit var getDailyForecastUseCase: GetDailyForecastUseCase
    private lateinit var savedStateHandle: SavedStateHandle
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getDailyForecastUseCase = mockk(relaxed = true)
        savedStateHandle = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should be correct when no date provided`() = runTest {
        val dateStateFlow = MutableStateFlow<String?>(null)
        every { savedStateHandle.getStateFlow<String?>("date", null) } returns dateStateFlow

        val viewModel = DailyForecastViewModel(savedStateHandle, getDailyForecastUseCase)

        val initialState = viewModel.uiState.value
        assertNull(initialState.dailyForecast)
        assertNull(initialState.errorMessage)
    }

    @Test
    fun `should load forecast when date is provided`() = runTest {
        val date = LocalDate.of(2024, 1, 1)
        val dateString = date.toString()
        val mockForecast = DailyForecastTestData.createDefault(date)

        val dateStateFlow = MutableStateFlow<String?>(dateString)
        every { savedStateHandle.getStateFlow<String?>("date", null) } returns dateStateFlow
        every { getDailyForecastUseCase(date) } returns flowOf(mockForecast)

        val viewModel = DailyForecastViewModel(savedStateHandle, getDailyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(mockForecast, state.dailyForecast)
        assertNull(state.errorMessage)

        job.cancel()
    }

    @Test
    fun `should handle null forecast data`() = runTest {
        val date = LocalDate.of(2024, 1, 1)
        val dateString = date.toString()

        val dateStateFlow = MutableStateFlow<String?>(dateString)
        every { savedStateHandle.getStateFlow<String?>("date", null) } returns dateStateFlow
        every { getDailyForecastUseCase(date) } returns flowOf(null)

        val viewModel = DailyForecastViewModel(savedStateHandle, getDailyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.dailyForecast)
        assertNull(state.errorMessage)

        job.cancel()
    }

    @Test
    fun `should set error message on forecast loading failure`() = runTest {
        val date = LocalDate.of(2024, 1, 1)
        val dateString = date.toString()
        val errorMessage = "Network error"

        val dateStateFlow = MutableStateFlow<String?>(dateString)
        every { savedStateHandle.getStateFlow<String?>("date", null) } returns dateStateFlow
        every { getDailyForecastUseCase(date) } returns flow { throw Exception(errorMessage) }

        val viewModel = DailyForecastViewModel(savedStateHandle, getDailyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.dailyForecast)
        assertEquals(errorMessage, state.errorMessage)

        job.cancel()
    }

    @Test
    fun `should set unknown error message on failure with null message`() = runTest {
        val date = LocalDate.of(2024, 1, 1)
        val dateString = date.toString()

        val dateStateFlow = MutableStateFlow<String?>(dateString)
        every { savedStateHandle.getStateFlow<String?>("date", null) } returns dateStateFlow
        every { getDailyForecastUseCase(date) } returns flow { throw RuntimeException() }

        val viewModel = DailyForecastViewModel(savedStateHandle, getDailyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.dailyForecast)
        assertEquals("Unknown error occurred", state.errorMessage)

        job.cancel()
    }

    @Test
    fun `should handle date changes reactively`() = runTest {
        val date1 = LocalDate.of(2024, 1, 1)
        val date2 = LocalDate.of(2024, 1, 2)
        val dateString1 = date1.toString()
        val dateString2 = date2.toString()
        val mockForecast1 = DailyForecastTestData.createDefault(date1)
        val mockForecast2 = DailyForecastTestData.createDefault(date2)

        every { getDailyForecastUseCase(date1) } returns flowOf(mockForecast1)
        every { getDailyForecastUseCase(date2) } returns flowOf(mockForecast2)

        // Start with first date
        val dateStateFlow = MutableStateFlow<String?>(dateString1)
        every { savedStateHandle.getStateFlow<String?>("date", null) } returns dateStateFlow

        val viewModel = DailyForecastViewModel(savedStateHandle, getDailyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val states = mutableListOf<DailyForecastUiState>()
        val job = launch {
            viewModel.uiState.collect { states.add(it) }
        }

        testDispatcher.scheduler.advanceUntilIdle()

        // Update to second date
        dateStateFlow.value = dateString2
        testDispatcher.scheduler.advanceUntilIdle()

        // Should end up with the second forecast
        val finalState = viewModel.uiState.value
        assertEquals(mockForecast2, finalState.dailyForecast)
        assertNull(finalState.errorMessage)

        job.cancel()
    }

    @Test
    fun `should handle invalid date string gracefully`() = runTest {
        val invalidDateString = "invalid-date"

        val dateStateFlow = MutableStateFlow<String?>(invalidDateString)
        every { savedStateHandle.getStateFlow<String?>("date", null) } returns dateStateFlow

        val viewModel = DailyForecastViewModel(savedStateHandle, getDailyForecastUseCase)

        // Start collecting to trigger WhileSubscribed
        val job = launch {
            viewModel.uiState.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.dailyForecast)
        // The error might be from date parsing or from the use case
        // Since LocalDate.parse throws DateTimeParseException, it should be caught by the catch block

        job.cancel()
    }

}