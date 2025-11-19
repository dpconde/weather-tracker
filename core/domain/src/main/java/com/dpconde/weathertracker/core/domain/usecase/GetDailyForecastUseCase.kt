package com.dpconde.weathertracker.core.domain.usecase

import com.dpconde.weathertracker.core.domain.repository.LocationRepository
import com.dpconde.weathertracker.core.domain.repository.WeatherRepository
import com.dpconde.weathertracker.core.model.DailyForecast
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import java.time.LocalDate
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class GetDailyForecastUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val locationRepository: LocationRepository
) {
    operator fun invoke(
        date: LocalDate,
        forceRefresh: Boolean = false
    ): Flow<DailyForecast?> {
        return locationRepository.getCurrentLocation().flatMapLatest { location ->
            weatherRepository.getForecastByDate(
                date = date,
                latitude = location.latitude,
                longitude = location.longitude,
                forceRefresh = forceRefresh
            )
        }
    }
}