package com.dpconde.weathertracker.core.data.repository

import com.dpconde.weathertracker.core.database.datasource.WeatherLocalDataSource
import com.dpconde.weathertracker.core.domain.repository.WeatherRepository
import com.dpconde.weathertracker.core.model.DailyForecast
import com.dpconde.weathertracker.core.network.datasource.WeatherNetworkDataSource
import com.dpconde.weathertracker.core.network.model.toDomainModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart
import java.time.LocalDate
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val weatherNetworkDataSource: WeatherNetworkDataSource,
    private val weatherLocalDataSource: WeatherLocalDataSource
) : WeatherRepository {

    companion object {
        private val CACHE_TIMEOUT_MILLIS = TimeUnit.HOURS.toMillis(1) // 1 hour cache
    }

    override fun getWeeklyForecast(
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean
    ): Flow<List<DailyForecast>> {
        val startDate = LocalDate.now()
        val endDate = startDate.plusDays(6)

        return weatherLocalDataSource.getWeeklyForecast(startDate).onStart {
            if (forceRefresh || shouldRefreshData(startDate, endDate)) {
                refreshDataFromNetwork(latitude, longitude)
            }
        }
    }

    override fun getForecastByDate(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean
    ): Flow<DailyForecast?> {
        return weatherLocalDataSource.getForecastByDate(date).onStart {
            val endDate = date.plusDays(6) // Get weekly forecast that includes this date
            if (forceRefresh || shouldRefreshData(date, endDate)) {
                refreshDataFromNetwork(latitude, longitude)
            }
        }
    }

    override suspend fun refreshWeeklyForecast(
        latitude: Double,
        longitude: Double
    ): Result<Unit> {
        return refreshDataFromNetwork(latitude, longitude)
    }

    override suspend fun clearCachedData() {
        weatherLocalDataSource.clearAllForecasts()
    }

    private suspend fun shouldRefreshData(startDate: LocalDate, endDate: LocalDate): Boolean {
        // Check if we have data for the requested range
        if (!weatherLocalDataSource.hasDataForDateRange(startDate, endDate)) {
            return true
        }

        // Check if data is stale
        val lastUpdated = weatherLocalDataSource.getLastUpdatedForDateRange(startDate, endDate)
        return if (lastUpdated != null) {
            System.currentTimeMillis() - lastUpdated > CACHE_TIMEOUT_MILLIS
        } else {
            true
        }
    }

    private suspend fun refreshDataFromNetwork(
        latitude: Double,
        longitude: Double
    ): Result<Unit> {
        return try {
            val response = weatherNetworkDataSource.getWeeklyForecast(
                latitude = latitude,
                longitude = longitude
            )
            val forecasts = response.toDomainModel()

            // Clear old data and insert fresh data
            val oldDate = LocalDate.now().minusDays(1)
            weatherLocalDataSource.deleteOldForecasts(oldDate)
            weatherLocalDataSource.insertForecasts(forecasts)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}