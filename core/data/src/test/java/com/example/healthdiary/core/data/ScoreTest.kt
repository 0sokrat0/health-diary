package com.example.healthdiary.core.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreTest {
    @Test
    fun perfectDayScoresOneHundredAndAnEmptyDayZero() {
        assertEquals(100, healthScore(Day("2026-11-23", 2000, 8f, 5, 9000, 0)))
        assertEquals(0, healthScore(Day("2026-11-23")))
    }

    @Test
    fun tooMuchCoffeeTakesAtMostTenPoints() {
        val base = Day("2026-11-23", 2000, 7f, 5, 8000)
        assertEquals(100, healthScore(base))
        assertEquals(90, healthScore(base.copy(coffee = 10)))
    }

    @Test
    fun bmiAndCategoryFollowWhoScale() {
        assertEquals(22.5f, bmi(72.9f, 180), 0.05f)
        assertEquals("норма", bmiCategory(22.5f))
        assertEquals("нет данных", bmiCategory(bmi(0f, 180)))
        assertEquals(59.9f, normalWeightRange(180).start, 0.05f)
        assertEquals(81f, normalWeightRange(180).endInclusive, 0.05f)
    }

    @Test
    fun symptomTagsRoundTrip() {
        assertEquals(
            listOf("Голова", "Спина"),
            Day("2026-11-23", symptoms = "Голова,Спина").symptomList(),
        )
        assertEquals(emptyList<String>(), Day("2026-11-23").symptomList())
    }
}
