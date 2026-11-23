package com.example.healthdiary.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import java.security.MessageDigest
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import org.junit.Test

class AiTest {
    @Test
    fun `reply text is taken from the first choice and trimmed`() {
        assertEquals("Пейте воду.", parseReply("""{"choices":[{"message":{"role":"assistant","content":" Пейте воду.\n"}}]}"""))
    }

    @Test
    fun `error message comes from the error object or the raw body`() {
        assertEquals("No auth", parseError("""{"error":{"code":401,"message":"No auth"}}"""))
        assertEquals("oops", parseError("oops"))
    }

    @Test
    fun `prompts contain the numbers the model must see`() {
        val day = Day("2026-11-23", 1250, 4.5f, 3)
        assertTrue("1250" in todayPrompt(day, 0f) && "4.5" in todayPrompt(day, 0f))
        assertTrue("норма" in todayPrompt(day, 22.5f) && "ИМТ" !in todayPrompt(day, 0f))
        assertTrue("2026-11-23" in weekPrompt(listOf(day)))
    }

    @Test
    fun `built in key decrypts when the build has one`() {
        assumeTrue(AiKey.isAvailable)
        assertTrue(AiKey.value().startsWith("sk-"))
    }

    @Test
    fun `round trip of the same scheme gradle uses`() {
        val salt = ByteArray(16) { it.toByte() }
        val iv = ByteArray(12) { (it + 1).toByte() }
        val secret = SecretKeySpec(MessageDigest.getInstance("SHA-256").digest(salt), "AES")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, secret, GCMParameterSpec(128, iv)) }
        val encoded = Base64.getEncoder().encodeToString(iv + cipher.doFinal("sk-or-secret".toByteArray()))
        assertEquals("sk-or-secret", decryptKey(encoded, Base64.getEncoder().encodeToString(salt)))
    }
}
