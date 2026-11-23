package com.example.healthdiary.repo.webapi

import com.example.healthdiary.entity.Day
import com.example.healthdiary.usecase.todayPrompt
import com.example.healthdiary.usecase.weekPrompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiTest {
    @Test
    fun replyTextIsTakenFromTheFirstChoiceAndTrimmed() {
        assertEquals(
            "Пейте воду.",
            parseReply(
                """{"choices":[{"message":{"role":"assistant","content":" Пейте воду.\n"}}]}"""
            ),
        )
    }

    @Test
    fun errorMessageComesFromTheErrorObjectOrTheRawBody() {
        assertEquals("No auth", parseError("""{"error":{"code":401,"message":"No auth"}}"""))
        assertEquals("oops", parseError("oops"))
    }

    @Test
    fun promptsContainTheNumbersTheModelMustSee() {
        val day = Day("2026-11-23", 1250, 4.5f, 3)
        assertTrue("1250" in todayPrompt(day, 0f) && "4.5" in todayPrompt(day, 0f))
        assertTrue("норма" in todayPrompt(day, 22.5f) && "ИМТ" !in todayPrompt(day, 0f))
        assertTrue("2026-11-23" in weekPrompt(listOf(day)))
    }
}
