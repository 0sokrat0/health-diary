pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "HealthDiary"
include(":app", ":core:data", ":core:ui", ":core:notifications", ":feature:today", ":feature:journal", ":feature:medicines", ":feature:stats")
