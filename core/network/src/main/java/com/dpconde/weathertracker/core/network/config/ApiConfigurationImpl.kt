package com.dpconde.weathertracker.core.network.config

import com.dpconde.weathertracker.core.network.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiConfigurationImpl @Inject constructor() : ApiConfiguration {

    override fun getOpenWeatherApiKey(): String {
        val apiKey = BuildConfig.OPENWEATHER_API_KEY
        require(apiKey.isNotEmpty()) {
            "OpenWeather API key is not configured. Please add OPENWEATHER_API_KEY to your local.properties or environment variables."
        }
        return apiKey
    }
}