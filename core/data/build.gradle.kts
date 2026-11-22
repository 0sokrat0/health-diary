import java.security.MessageDigest
import java.util.Base64
import java.util.Properties
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

// Ключ OpenRouter берётся из local.properties (openrouter.key=...) или переменной OPENROUTER_API_KEY и кладётся в BuildConfig
// только зашифрованным AES-GCM. Это защита от случайной утечки (git, поиск строк в APK), а не от целенаправленного взлома.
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
    namespace = "com.example.healthdiary.core.data"
    buildFeatures.buildConfig = true
    defaultConfig {
        val (encrypted, salt) = encrypt(aiKey)
        buildConfigField("String", "AI_KEY_ENC", "\"$encrypted\"")
        buildConfigField("String", "AI_KEY_SALT", "\"$salt\"")
    }
}

dependencies {
    api("androidx.room:room-ktx:2.6.1")
    api("androidx.health.connect:connect-client:1.1.0")
    implementation("androidx.room:room-runtime:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
