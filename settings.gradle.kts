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
include(":app", ":core:data", ":core:ui", ":feature:today", ":feature:journal", ":feature:stats")
