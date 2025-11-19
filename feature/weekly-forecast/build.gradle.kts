plugins {
    id("weathertracker.android.feature")
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.dpconde.weathertracker.feature.weeklyforecast"
}

dependencies {
    testImplementation(testFixtures(projects.core.model))
    androidTestImplementation(testFixtures(projects.core.model))
}