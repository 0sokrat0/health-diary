package com.example.healthdiary.usecase

import com.example.healthdiary.entity.COFFEE_LIMIT
import com.example.healthdiary.entity.Day
import com.example.healthdiary.entity.SLEEP_GOAL_HOURS
import com.example.healthdiary.entity.STEPS_GOAL
import com.example.healthdiary.entity.WATER_GOAL_ML
import com.example.healthdiary.entity.healthScore
import java.time.LocalDate

const val STREAK_MIN_SCORE = 60

data class Challenge(val title: String, val hint: String, val progress: Float) {
    val done: Boolean
        get() = progress >= 1f
}

private fun ratio(value: Float, goal: Float) = (value / goal).coerceIn(0f, 1f)

fun challengeFor(day: Day, date: LocalDate = LocalDate.now()): Challenge =
    when (date.dayOfYear % 5) {
        0 ->
            Challenge(
                "Водный марафон",
                "Выпейте $WATER_GOAL_ML мл, сейчас ${day.waterMl}",
                ratio(day.waterMl.toFloat(), WATER_GOAL_ML.toFloat()),
            )
        1 ->
            Challenge(
                "Выспаться",
                "Проспите хотя бы ${SLEEP_GOAL_HOURS.toInt()} часов, записано ${day.sleepHours}",
                ratio(day.sleepHours, SLEEP_GOAL_HOURS),
            )
        2 ->
            Challenge(
                "Тысячи шагов",
                "Пройдите $STEPS_GOAL шагов, сейчас ${day.steps}",
                ratio(day.steps.toFloat(), STEPS_GOAL.toFloat()),
            )
        3 ->
            Challenge(
                "День без лишнего кофе",
                "Не больше $COFFEE_LIMIT чашек, выпито ${day.coffee}",
                if (day.coffee <= COFFEE_LIMIT) 1f else 0f,
            )
        else ->
            Challenge(
                "Прислушаться к себе",
                "Отметьте самочувствие и выпейте 1000 мл воды",
                (if (day.mood > 0) 0.5f else 0f) + ratio(day.waterMl.toFloat(), 1000f) / 2,
            )
    }

fun dayStreak(history: List<Day>, today: LocalDate = LocalDate.now()): Int {
    val good = history.filter { healthScore(it) >= STREAK_MIN_SCORE }.map { it.date }.toSet()
    var cursor = if (today.toString() in good) today else today.minusDays(1)
    var streak = 0
    while (cursor.toString() in good) {
        streak++
        cursor = cursor.minusDays(1)
    }
    return streak
}
