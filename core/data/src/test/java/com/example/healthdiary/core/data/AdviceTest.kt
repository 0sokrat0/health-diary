package com.example.healthdiary.core.data

import org.junit.Assert.assertEquals
import java.time.LocalDate
import org.junit.Test

class AdviceTest {
    @Test
    fun `normal day gets praise`() {
        assertEquals(listOf("Всё в норме, так держать."), adviceFor(Day("2026-11-22", 2000, 8f, 4), 2000))
    }

    @Test
    fun `low water short sleep and low mood each get advice`() {
        assertEquals(3, adviceFor(Day("2026-11-22", 500, 5f, 1), 2000).size)
    }

    @Test
    fun `streak counts consecutive days and ignores unfinished today`() {
        val today = LocalDate.parse("2026-11-22")
        val days = listOf(Day("2026-11-22", 500), Day("2026-11-21", 2100), Day("2026-11-20", 2000), Day("2026-11-18", 2500))
        assertEquals(2, streak(days, today, 2000))
    }

    @Test
    fun `sleep verdict follows hour thresholds`() {
        assertEquals("Не отмечен", sleepVerdict(0f))
        assertEquals("Мало", sleepVerdict(5f))
        assertEquals("Отлично", sleepVerdict(7.5f))
    }
}
