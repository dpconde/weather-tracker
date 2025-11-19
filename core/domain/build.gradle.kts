plugins {
    id("weathertracker.android.library")
    id("weathertracker.android.hilt")
}

android {
    namespace = "com.dpconde.weathertracker.core.domain"
}

dependencies {
    implementation(projects.core.model)
    testImplementation(testFixtures(projects.core.model))
}