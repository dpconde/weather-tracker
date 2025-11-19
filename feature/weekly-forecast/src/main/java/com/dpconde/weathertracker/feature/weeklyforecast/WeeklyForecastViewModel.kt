package com.dpconde.weathertracker.feature.weeklyforecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dpconde.weathertracker.core.domain.usecase.GetWeeklyForecastUseCase
import com.dpconde.weathertracker.core.model.DailyForecast
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeeklyForecastViewModel @Inject constructor(
    private val getWeeklyForecastUseCase: GetWeeklyForecastUseCase
) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _weeklyForecast: StateFlow<List<DailyForecast>> = getWeeklyForecastUseCase()
        .catch {
            _error.value = it.message ?: "Unknown error occurred"
            emit(emptyList())
        }.stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val uiState: StateFlow<WeeklyForecastUiState> = combine(
        _loading,
        _weeklyForecast,
        _error
    ){ loading, forecast, error ->
        WeeklyForecastUiState(loading, forecast, error)
    }.stateIn(
        viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WeeklyForecastUiState(isLoading = true)
    )

    fun refreshData() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                val result = getWeeklyForecastUseCase.refresh()

                if (result.isFailure) {
                    _error.value = result.exceptionOrNull()?.message ?: "Refresh failed"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Refresh failed"
            } finally {
                _loading.value = false
            }
        }
    }
}

data class WeeklyForecastUiState(
    val isLoading: Boolean = false,
    val dailyForecastList: List<DailyForecast> = emptyList(),
    val errorMessage: String? = null
)