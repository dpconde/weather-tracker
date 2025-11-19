package com.dpconde.weathertracker.feature.dailyforecast

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dpconde.weathertracker.core.domain.usecase.GetDailyForecastUseCase
import com.dpconde.weathertracker.core.model.DailyForecast
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DailyForecastViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDailyForecastUseCase: GetDailyForecastUseCase
) : ViewModel() {

    private val error = MutableStateFlow<String?>(null)
    private val dailyForecast: StateFlow<DailyForecast?> =
        savedStateHandle.getStateFlow<String?>("date", null)
            .flatMapLatest { date ->
                if (date == null) {
                    flowOf(null)
                } else {
                    getDailyForecastUseCase(LocalDate.parse(date))
                }
            }
            .catch {
                error.value = it.message ?: "Unknown error occurred"
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )


    val uiState: StateFlow<DailyForecastUiState> = combine(
        dailyForecast,
        error
    ){forecast, error ->
        DailyForecastUiState(forecast, error)
    }.stateIn(
        viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DailyForecastUiState()
    )
}

data class DailyForecastUiState(
    val dailyForecast: DailyForecast? = null,
    val errorMessage: String? = null
)