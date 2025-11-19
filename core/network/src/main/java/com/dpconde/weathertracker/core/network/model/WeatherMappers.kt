package com.dpconde.weathertracker.core.network.model

import com.dpconde.weathertracker.core.model.DailyForecast
import com.dpconde.weathertracker.core.model.FeelsLikeTemperature
import com.dpconde.weathertracker.core.model.TemperatureRange
import com.dpconde.weathertracker.core.model.WeatherCondition
import java.time.Instant
import java.time.ZoneId

fun WeatherResponse.toDomainModel(timeZone: ZoneId = ZoneId.systemDefault()): List<DailyForecast> {
    return daily.map { it.toDomainModel(timeZone) }
}

fun DailyWeather.toDomainModel(timeZone: ZoneId = ZoneId.systemDefault()): DailyForecast {
    val date = Instant.ofEpochSecond(dt).atZone(timeZone).toLocalDate()
    val sunriseTime = Instant.ofEpochSecond(sunrise).atZone(timeZone).toLocalTime()
    val sunsetTime = Instant.ofEpochSecond(sunset).atZone(timeZone).toLocalTime()

    return DailyForecast(
        date = date,
        sunrise = sunriseTime,
        sunset = sunsetTime,
        temperature = temp.toDomainModel(),
        feelsLike = feelsLike.toDomainModel(),
        pressure = pressure,
        humidity = humidity,
        windSpeed = windSpeed,
        windDirection = windDirection,
        windGust = windGust,
        weather = weather.firstOrNull()?.toDomainModel()
            ?: WeatherCondition(0, "Unknown", "Unknown weather", "01d"),
        cloudCover = clouds,
        precipitationProbability = pop,
        rainAmount = rain,
        snowAmount = snow,
        uvIndex = uvi
    )
}

fun Temperature.toDomainModel(): TemperatureRange {
    return TemperatureRange(
        min = min,
        max = max,
        day = day,
        night = night,
        evening = eve,
        morning = morn
    )
}

fun FeelsLike.toDomainModel(): FeelsLikeTemperature {
    return FeelsLikeTemperature(
        day = day,
        night = night,
        evening = eve,
        morning = morn
    )
}

fun Weather.toDomainModel(): WeatherCondition {
    return WeatherCondition(
        id = id,
        main = main,
        description = description,
        iconCode = icon
    )
}