plugins {
    id("advent.kotlin-module")
}

dependencies {
    implementation(libs.kotlinx.coroutines)
    implementation(libs.ktor.client.java)
    implementation(libs.ktor.client.logging.jvm)
    implementation(libs.logback.classic)
    implementation(libs.z3.turnkey)

    testImplementation(kotlin("test"))
    testImplementation(libs.strikt.core)
}
