package com.dpconde.weathertracker.core.model

import kotlinx.serialization.Serializable

@Serializable
data class FeelsLikeTemperature(
    val day: Double,
    val night: Double,
    val evening: Double,
    val morning: Double
)