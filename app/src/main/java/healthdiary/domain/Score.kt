package healthdiary.domain

import healthdiary.data.model.COFFEE_LIMIT
import healthdiary.data.model.Day
import healthdiary.data.model.MOOD_LEVELS
import healthdiary.data.model.SLEEP_GOAL_HOURS
import healthdiary.data.model.STEPS_GOAL
import healthdiary.data.model.WATER_GOAL_ML

private const val WATER_POINTS = 30
private const val SLEEP_POINTS = 30
private const val STEPS_POINTS = 20
private const val MOOD_POINTS = 20
private const val COFFEE_PENALTY_PER_CUP = 5
private const val MAX_COFFEE_PENALTY = 10
private const val MAX_SCORE = 100

fun healthScore(day: Day): Int {
    fun part(value: Float, goal: Float, points: Int) = (value / goal).coerceIn(0f, 1f) * points
    val score =
        part(day.waterMl.toFloat(), WATER_GOAL_ML.toFloat(), WATER_POINTS) +
            part(day.sleepHours, SLEEP_GOAL_HOURS, SLEEP_POINTS) +
            part(day.steps.toFloat(), STEPS_GOAL.toFloat(), STEPS_POINTS) +
            part(day.mood.toFloat(), MOOD_LEVELS.toFloat(), MOOD_POINTS) -
            ((day.coffee - COFFEE_LIMIT) * COFFEE_PENALTY_PER_CUP).coerceIn(0, MAX_COFFEE_PENALTY)
    return score.toInt().coerceIn(0, MAX_SCORE)
}

fun scoreVerdict(score: Int) =
    when {
        score >= 80 -> "Отлично"
        score >= 60 -> "Хорошо"
        score >= 40 -> "Средне"
        else -> "Можно лучше"
    }
