package com.dpconde.weathertracker.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class Temperature(
    val day: Double,
    val min: Double,
    val max: Double,
    val night: Double,
    val eve: Double,
    val morn: Double
)