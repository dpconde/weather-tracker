package com.dpconde.weathertracker.core.model

import kotlinx.serialization.Serializable

@Serializable
data class TemperatureRange(
    val min: Double,
    val max: Double,
    val day: Double,
    val night: Double,
    val evening: Double,
    val morning: Double
)