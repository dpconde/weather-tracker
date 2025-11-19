import java.util.Properties

plugins {
    id("weathertracker.android.library")
    id("weathertracker.android.hilt")
    alias(libs.plugins.kotlinx.serialization)
}

android {
    namespace = "com.dpconde.weathertracker.core.network"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // Load API key from local.properties or environment variables
        val localProperties = project.rootProject.file("local.properties")
        val properties = Properties()
        if (localProperties.exists()) {
            properties.load(localProperties.inputStream())
        }

        val openWeatherApiKey = properties.getProperty("OPENWEATHER_API_KEY")
            ?: System.getenv("OPENWEATHER_API_KEY")
            ?: ""

        buildConfigField("String", "OPENWEATHER_API_KEY", "\"$openWeatherApiKey\"")
    }
}

dependencies {
    implementation(projects.core.model)

    // Networking
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.kotlin.serialization)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
}