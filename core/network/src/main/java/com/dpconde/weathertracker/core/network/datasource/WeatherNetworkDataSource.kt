package com.dpconde.weathertracker.core.network.datasource

import com.dpconde.weathertracker.core.network.model.WeatherResponse

interface WeatherNetworkDataSource {
    suspend fun getWeeklyForecast(
        latitude: Double,
        longitude: Double
    ): WeatherResponse
}
