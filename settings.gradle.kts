pluginManagement {
    includeBuild("build-logic")
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.7.0"
}
rootProject.name = "Advent-of-Code"
include("common")
include("year-2015")
include("year-2016")
include("year-2017")
include("year-2018")
include("year-2019")
include("year-2020")
include("year-2021")
include("year-2022")
include("year-2023")
include("year-2024")
include("year-2025")
include("year-2026")
