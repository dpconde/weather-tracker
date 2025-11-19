package com.dpconde.weathertracker.core.domain.usecase

import com.dpconde.weathertracker.core.domain.repository.LocationRepository
import com.dpconde.weathertracker.core.domain.repository.WeatherRepository
import com.dpconde.weathertracker.core.model.DailyForecast
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

class GetWeeklyForecastUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val locationRepository: LocationRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(
        forceRefresh: Boolean = false
    ): Flow<List<DailyForecast>> {
        return locationRepository.getCurrentLocation().flatMapLatest { location ->
            weatherRepository.getWeeklyForecast(
                latitude = location.latitude,
                longitude = location.longitude,
                forceRefresh = forceRefresh
            )
        }
    }

    suspend fun refresh(): Result<Unit> {
        val location = locationRepository.getCurrentLocation().first()
        return weatherRepository.refreshWeeklyForecast(
            latitude = location.latitude,
            longitude = location.longitude
        )
    }
}