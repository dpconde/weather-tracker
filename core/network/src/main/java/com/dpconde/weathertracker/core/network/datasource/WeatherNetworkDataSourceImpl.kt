package com.dpconde.weathertracker.core.network.datasource

import com.dpconde.weathertracker.core.network.api.OpenWeatherApiService
import com.dpconde.weathertracker.core.network.config.ApiConfiguration
import com.dpconde.weathertracker.core.network.model.WeatherResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherNetworkDataSourceImpl @Inject constructor(
    private val apiService: OpenWeatherApiService,
    private val apiConfiguration: ApiConfiguration
) : WeatherNetworkDataSource {

    override suspend fun getWeeklyForecast(
        latitude: Double,
        longitude: Double
    ): WeatherResponse {
        val configuredApiKey = apiConfiguration.getOpenWeatherApiKey()
        return apiService.getWeeklyForecast(
            latitude = latitude,
            longitude = longitude,
            apiKey = configuredApiKey
        )
    }
}