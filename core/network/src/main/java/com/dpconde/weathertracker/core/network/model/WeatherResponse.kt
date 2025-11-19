package com.dpconde.weathertracker.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    @SerialName("lat") val latitude: Double,
    @SerialName("lon") val longitude: Double,
    val timezone: String,
    @SerialName("timezone_offset") val timezoneOffset: Int,
    val daily: List<DailyWeather>
)