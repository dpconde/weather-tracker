plugins {
    id("weathertracker.android.library")
    id("weathertracker.android.hilt")
}

android {
    namespace = "com.dpconde.weathertracker.core.data"
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.core.database)
    testImplementation(testFixtures(projects.core.model))
}