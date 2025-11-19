package com.dpconde.weathertracker.core.network.api

import com.dpconde.weathertracker.core.network.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenWeatherApiService {
    @GET("data/3.0/onecall")
    suspend fun getWeeklyForecast(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("exclude") exclude: String = "current,minutely,hourly,alerts",
        @Query("units") units: String = "metric"
    ): WeatherResponse
}