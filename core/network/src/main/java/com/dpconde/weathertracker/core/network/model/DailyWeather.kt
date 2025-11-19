package com.dpconde.weathertracker.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DailyWeather(
    val dt: Long,
    val sunrise: Long,
    val sunset: Long,
    val moonrise: Long,
    val moonset: Long,
    @SerialName("moon_phase") val moonPhase: Double,
    val temp: Temperature,
    @SerialName("feels_like") val feelsLike: FeelsLike,
    val pressure: Int,
    val humidity: Int,
    @SerialName("dew_point") val dewPoint: Double,
    @SerialName("wind_speed") val windSpeed: Double,
    @SerialName("wind_deg") val windDirection: Int,
    @SerialName("wind_gust") val windGust: Double? = null,
    val weather: List<Weather>,
    val clouds: Int,
    val pop: Double, // Probability of precipitation
    val rain: Double? = null,
    val snow: Double? = null,
    val uvi: Double
)