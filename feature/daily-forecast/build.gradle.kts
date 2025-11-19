plugins {
    id("weathertracker.android.feature")
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.dpconde.weathertracker.feature.dailyforecast"
}