package com.example.healthdiary.core.data

import java.security.MessageDigest
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

private const val GCM_TAG_BITS = 128
private const val IV_BYTES = 12

/** Расшифровывает ключ, который Gradle зашифровал при сборке: первые 12 байт это IV, ключ AES равен SHA-256 соли. */
internal fun decryptKey(encrypted: String, salt: String): String {
    val raw = Base64.getDecoder().decode(encrypted)
    val secret = SecretKeySpec(MessageDigest.getInstance("SHA-256").digest(Base64.getDecoder().decode(salt)), "AES")
    val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.DECRYPT_MODE, secret, GCMParameterSpec(GCM_TAG_BITS, raw, 0, IV_BYTES)) }
    return String(cipher.doFinal(raw, IV_BYTES, raw.size - IV_BYTES))
}

/** Встроенный ключ OpenRouter: лежит в APK только в зашифрованном виде. */
object AiKey {
    val isAvailable: Boolean get() = BuildConfig.AI_KEY_ENC.isNotEmpty()

    fun value(): String = decryptKey(BuildConfig.AI_KEY_ENC, BuildConfig.AI_KEY_SALT)
}
