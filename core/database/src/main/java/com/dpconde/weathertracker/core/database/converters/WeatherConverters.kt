package com.dpconde.weathertracker.core.database.converters

import androidx.room.TypeConverter
import com.dpconde.weathertracker.core.model.FeelsLikeTemperature
import com.dpconde.weathertracker.core.model.TemperatureRange
import com.dpconde.weathertracker.core.model.WeatherCondition
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WeatherConverters {
    @TypeConverter
    fun fromTemperatureRange(temperatureRange: TemperatureRange?): String? {
        return temperatureRange?.let {
            Json.encodeToString(temperatureRange)
        }
    }

    @TypeConverter
    fun toTemperatureRange(json: String?): TemperatureRange? {
        return json?.let {
            Json.decodeFromString<TemperatureRange>(it)
        }
    }

    @TypeConverter
    fun fromFeelsLikeTemperature(feelsLike: FeelsLikeTemperature?): String? {
        return feelsLike?.let {
            Json.encodeToString(feelsLike)
        }
    }

    @TypeConverter
    fun toFeelsLikeTemperature(json: String?): FeelsLikeTemperature? {
        return json?.let {
            Json.decodeFromString<FeelsLikeTemperature>(it)
        }
    }

    @TypeConverter
    fun fromWeatherCondition(weather: WeatherCondition?): String? {
        return weather?.let {
            Json.encodeToString(weather)
        }
    }

    @TypeConverter
    fun toWeatherCondition(json: String?): WeatherCondition? {
        return json?.let {
            Json.decodeFromString<WeatherCondition>(it)
        }
    }
}