package com.example.healthdiary.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
        assertTrue("1250" in todayPrompt(day) && "4.5" in todayPrompt(day))
        assertTrue("2026-11-23" in weekPrompt(listOf(day)))
    }
}
