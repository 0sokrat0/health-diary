package com.example.healthdiary.core.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AdviceTest {
    @Test
    fun `normal day gets praise`() {
        assertEquals(listOf("Всё в норме, так держать."), adviceFor(Day("2026-11-22", 2000, 8f, 4)))
    }

    @Test
    fun `low water short sleep and low mood each get advice`() {
        assertEquals(3, adviceFor(Day("2026-11-22", 500, 5f, 1)).size)
    }

    @Test
    fun `sleep verdict follows hour thresholds`() {
        assertEquals("Не отмечен", sleepVerdict(0f))
        assertEquals("Мало", sleepVerdict(5f))
        assertEquals("Отлично", sleepVerdict(7.5f))
    }

    @Test
    fun `week report lists every day and the average`() {
        val report = weekReport(listOf(Day("2026-11-22", 1000, 7f, 4), Day("2026-11-23", 2000, 8f, 5)))
        assertEquals(4, report.lines().size)
        assertEquals("В среднем воды 1500 мл в день", report.lines().last())
    }
}
