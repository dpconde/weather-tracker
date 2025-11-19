plugins {
    id("weathertracker.jvm.library")
    alias(libs.plugins.kotlinx.serialization)
    `java-test-fixtures`
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
}
