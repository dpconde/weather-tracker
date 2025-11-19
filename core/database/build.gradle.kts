plugins {
    id("weathertracker.android.library")
    id("weathertracker.android.hilt")
    alias(libs.plugins.kotlinx.serialization)
}

android {
    namespace = "com.dpconde.weathertracker.core.database"
}

dependencies {
    implementation(projects.core.model)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Serialization for type converters
    implementation(libs.kotlinx.serialization.json)
}