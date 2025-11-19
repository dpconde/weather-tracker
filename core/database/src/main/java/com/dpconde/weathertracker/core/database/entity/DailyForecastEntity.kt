package com.dpconde.weathertracker.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dpconde.weathertracker.core.model.FeelsLikeTemperature
import com.dpconde.weathertracker.core.model.TemperatureRange
import com.dpconde.weathertracker.core.model.WeatherCondition
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "daily_forecasts")
data class DailyForecastEntity(
    @PrimaryKey
    val date: LocalDate,
    val sunrise: LocalTime,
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
    val uvIndex: Double,
    val lastUpdated: Long = System.currentTimeMillis()
)