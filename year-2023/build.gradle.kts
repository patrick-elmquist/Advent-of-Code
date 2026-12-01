plugins {
    id("advent.year-module")
}

group = "com.patrickelmquist"
version = "1.0-SNAPSHOT"

dependencies {
    implementation(libs.kotlinx.coroutines)
    testImplementation(kotlin("test"))
}
