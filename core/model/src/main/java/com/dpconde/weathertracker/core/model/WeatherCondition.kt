package com.dpconde.weathertracker.core.model

import kotlinx.serialization.Serializable

@Serializable
data class WeatherCondition(
    val id: Int,
    val main: String,
    val description: String,
    val iconCode: String
)