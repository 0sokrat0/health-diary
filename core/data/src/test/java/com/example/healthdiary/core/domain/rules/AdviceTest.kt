package com.example.healthdiary.core.domain.rules

import com.example.healthdiary.core.domain.model.Day
import org.junit.Assert.assertEquals
import org.junit.Test

class AdviceTest {
    @Test
    fun normalDayGetsPraise() {
        assertEquals(listOf("Всё в норме, так держать."), adviceFor(Day("2026-11-22", 2000, 8f, 4)))
    }

    @Test
    fun lowWaterShortSleepAndLowMoodEachGetAdvice() {
        assertEquals(3, adviceFor(Day("2026-11-22", 500, 5f, 1)).size)
    }

    @Test
    fun sleepVerdictFollowsHourThresholds() {
        assertEquals("Не отмечен", sleepVerdict(0f))
        assertEquals("Мало", sleepVerdict(5f))
        assertEquals("Отлично", sleepVerdict(7.5f))
    }

    @Test
    fun weekReportListsEveryDayAndTheAverage() {
        val report =
            weekReport(listOf(Day("2026-11-22", 1000, 7f, 4), Day("2026-11-23", 2000, 8f, 5)))
        assertEquals(4, report.lines().size)
        assertEquals("В среднем воды 1500 мл в день", report.lines().last())
    }
}
