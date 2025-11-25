package com.dpconde.weathertracker.di

import com.dpconde.weathertracker.core.data.di.RepositoryModule
import com.dpconde.weathertracker.core.domain.repository.LocationRepository
import com.dpconde.weathertracker.core.domain.repository.WeatherRepository
import com.dpconde.weathertracker.core.model.DailyForecast
import com.dpconde.weathertracker.core.model.DailyForecastTestData
import com.dpconde.weathertracker.core.model.Location
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [RepositoryModule::class]
)
object TestRepositoryModule {

    @Provides
    @Singleton
    fun provideWeatherRepository(): WeatherRepository = object : WeatherRepository {
        override fun getWeeklyForecast(
            latitude: Double,
            longitude: Double,
            forceRefresh: Boolean
        ): Flow<List<DailyForecast>> {
            return flowOf(DailyForecastTestData.createWeeklyForecast())
        }

        override fun getForecastByDate(
            date: LocalDate,
            latitude: Double,
            longitude: Double,
            forceRefresh: Boolean
        ): Flow<DailyForecast?> {
            val weeklyForecast = DailyForecastTestData.createWeeklyForecast()
            val forecast = weeklyForecast.find { it.date == date }
            return flowOf(forecast)
        }

        override suspend fun refreshWeeklyForecast(
            latitude: Double,
            longitude: Double
        ): Result<Unit> {
            return Result.success(Unit)
        }

        override suspend fun clearCachedData() {
            // No-op for test
        }
    }

    @Provides
    @Singleton
    fun provideLocationRepository(): LocationRepository = object : LocationRepository {
        override fun getCurrentLocation(): Flow<Location> {
            // Return Madrid coordinates as test data
            return flowOf(Location(latitude = 40.4983, longitude = -3.5676))
        }
    }
}