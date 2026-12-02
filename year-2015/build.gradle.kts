plugins {
    id("advent.year-module")
}

dependencies {
    implementation(libs.kotlinx.coroutines)
    implementation(libs.kotlinx.serialization)

    testImplementation(kotlin("test"))
}
