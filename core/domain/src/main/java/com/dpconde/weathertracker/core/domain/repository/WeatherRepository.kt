package com.dpconde.weathertracker.core.domain.repository

import com.dpconde.weathertracker.core.model.DailyForecast
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface WeatherRepository {
    fun getWeeklyForecast(
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean = false
    ): Flow<List<DailyForecast>>

    fun getForecastByDate(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean = false
    ): Flow<DailyForecast?>

    suspend fun refreshWeeklyForecast(
        latitude: Double,
        longitude: Double
    ): Result<Unit>

    suspend fun clearCachedData()
}