package com.dpconde.weathertracker.core.model

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalTime

@Serializable
data class DailyForecast(
    @Contextual
    val date: LocalDate,
    @Contextual
    val sunrise: LocalTime,
    @Contextual
    val sunset: LocalTime,
    val temperature: TemperatureRange,
    val feelsLike: FeelsLikeTemperature,
    val pressure: Int,
    val humidity: Int,
    val windSpeed: Double,
    val windDirection: Int,
    val windGust: Double?,
    val weather: WeatherCondition,
    val cloudCover: Int,
    val precipitationProbability: Double,
    val rainAmount: Double?,
    val snowAmount: Double?,
    val uvIndex: Double
)