plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.healthdiary.core.notifications"
}

dependencies {
    api(project(":core:data"))
    implementation("androidx.work:work-runtime-ktx:2.9.1")
}
