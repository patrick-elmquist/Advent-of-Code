plugins {
    alias(libs.plugins.kotlin.jvm)
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.kotlinx.coroutines)
    implementation(libs.ktor.client.java)
    implementation(libs.ktor.client.logging.jvm)
    implementation(libs.logback.classic)
    implementation(libs.z3.turnkey)

    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
