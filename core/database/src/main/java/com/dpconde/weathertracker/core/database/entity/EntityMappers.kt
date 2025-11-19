package com.dpconde.weathertracker.core.database.entity

import com.dpconde.weathertracker.core.model.DailyForecast

fun DailyForecast.toEntity(): DailyForecastEntity {
    return DailyForecastEntity(
        date = date,
        sunrise = sunrise,
        sunset = sunset,
        temperature = temperature,
        feelsLike = feelsLike,
        pressure = pressure,
        humidity = humidity,
        windSpeed = windSpeed,
        windDirection = windDirection,
        windGust = windGust,
        weather = weather,
        cloudCover = cloudCover,
        precipitationProbability = precipitationProbability,
        rainAmount = rainAmount,
        snowAmount = snowAmount,
        uvIndex = uvIndex
    )
}

fun DailyForecastEntity.toDomainModel(): DailyForecast {
    return DailyForecast(
        date = date,
        sunrise = sunrise,
        sunset = sunset,
        temperature = temperature,
        feelsLike = feelsLike,
        pressure = pressure,
        humidity = humidity,
        windSpeed = windSpeed,
        windDirection = windDirection,
        windGust = windGust,
        weather = weather,
        cloudCover = cloudCover,
        precipitationProbability = precipitationProbability,
        rainAmount = rainAmount,
        snowAmount = snowAmount,
        uvIndex = uvIndex
    )
}

fun List<DailyForecast>.toEntityList(): List<DailyForecastEntity> {
    return map { it.toEntity() }
}

fun List<DailyForecastEntity>.toDomainModelList(): List<DailyForecast> {
    return map { it.toDomainModel() }
}