plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.healthdiary.core.ui"
}

dependencies {
    api(project(":core:data"))
    api(platform("androidx.compose:compose-bom:2024.12.01"))
    api("androidx.compose.material3:material3")
    api("androidx.compose.material:material-icons-extended")
    api("io.coil-kt:coil-compose:2.7.0")
    api("com.airbnb.android:lottie-compose:6.6.2")
}
