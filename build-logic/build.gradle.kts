plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation(libs.kotlinGradlePlugin)
}

gradlePlugin {
    plugins {
        register("kotlinModule") {
            id = "advent.kotlin-module"
            implementationClass = "KotlinCompilerOptionsPlugin"
        }
        register("yearModule") {
            id = "advent.year-module"
            implementationClass = "YearModulePlugin"
        }
    }
}
