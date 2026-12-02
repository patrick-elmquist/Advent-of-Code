plugins {
    id("advent.year-module")
}

dependencies {
    implementation(libs.kotlinx.coroutines)
    implementation(libs.z3.turnkey)

    testImplementation(kotlin("test"))
}
