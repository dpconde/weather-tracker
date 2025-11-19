package com.dpconde.weathertracker.core.database.datasource

import com.dpconde.weathertracker.core.model.DailyForecast
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface WeatherLocalDataSource {

    fun getWeeklyForecast(startDate: LocalDate = LocalDate.now()): Flow<List<DailyForecast>>

    fun getForecastByDate(date: LocalDate): Flow<DailyForecast?>

    suspend fun insertForecasts(forecasts: List<DailyForecast>)

    suspend fun deleteOldForecasts(date: LocalDate)

    suspend fun hasDataForDateRange(startDate: LocalDate, endDate: LocalDate): Boolean

    suspend fun getLastUpdatedForDateRange(startDate: LocalDate, endDate: LocalDate): Long?

    suspend fun clearAllForecasts()
}
