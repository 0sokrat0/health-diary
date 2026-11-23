import java.security.MessageDigest
import java.util.Base64
import java.util.Properties
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val aiKey: String = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}.getProperty("openrouter.key") ?: System.getenv("OPENROUTER_API_KEY") ?: ""

fun encrypt(plain: String): Pair<String, String> {
    if (plain.isBlank()) return "" to ""
    val digest = MessageDigest.getInstance("SHA-256").digest(("healthdiary" + plain).toByteArray())
    val salt = digest.copyOfRange(0, 16)
    val iv = digest.copyOfRange(16, 28)
    val secret = SecretKeySpec(MessageDigest.getInstance("SHA-256").digest(salt), "AES")
    val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, secret, GCMParameterSpec(128, iv)) }
    val encoder = Base64.getEncoder()
    return encoder.encodeToString(iv + cipher.doFinal(plain.toByteArray())) to encoder.encodeToString(salt)
}

android {
    namespace = "com.example.healthdiary"
    compileSdk = 36
    buildFeatures.buildConfig = true

    defaultConfig {
        applicationId = "com.example.healthdiary"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        val (encrypted, salt) = encrypt(aiKey)
        buildConfigField("String", "AI_KEY_ENC", "\"$encrypted\"")
        buildConfigField("String", "AI_KEY_SALT", "\"$salt\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin.compilerOptions.jvmTarget.set(JvmTarget.JVM_17)

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("androidx.health.connect:connect-client:1.1.0")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.airbnb.android:lottie-compose:6.6.2")
    implementation("nl.dionsegijn:konfetti-compose:2.0.5")
    implementation("dev.chrisbanes.haze:haze:1.6.10")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
