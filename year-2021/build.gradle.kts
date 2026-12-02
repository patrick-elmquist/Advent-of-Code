plugins {
    id("advent.year-module")
}

dependencies {
    implementation(libs.kotlinx.coroutines)

    testImplementation(kotlin("test"))
}

tasks.test {
    // Day 24 keeps a large set of seen ALU states
    maxHeapSize = "4g"
}
