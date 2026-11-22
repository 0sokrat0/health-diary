package com.example.healthdiary.core.data

import java.time.LocalDate

const val ML_PER_KG = 30
const val SLEEP_GOAL_HOURS = 7f
const val LOW_MOOD = 2

/** Дневная норма воды по весу: 30 мл на килограмм. */
fun waterGoal(weightKg: Int) = weightKg * ML_PER_KG

/** Рекомендации по записи за день: простые правила, без обращения к сети. */
fun adviceFor(day: Day, goalMl: Int): List<String> = buildList {
    if (day.waterMl < goalMl) add("До нормы осталось выпить ${goalMl - day.waterMl} мл воды из $goalMl мл.")
    if (day.sleepHours == 0f) add("Отметьте, сколько вы спали.")
    else if (day.sleepHours < SLEEP_GOAL_HOURS) add("Сон меньше ${SLEEP_GOAL_HOURS.toInt()} часов: сегодня лягте пораньше.")
    if (day.mood in 1..LOW_MOOD) add("Самочувствие низкое: пройдитесь на свежем воздухе и выпейте воды.")
    if (isEmpty()) add("Всё в норме, так держать.")
}

/** Сколько дней подряд до сегодняшнего включительно выполнена норма воды. Сегодняшний день, пока норма не набрана, серию не рвёт. */
fun streak(days: List<Day>, today: LocalDate, goalMl: Int): Int {
    val byDate = days.associateBy { it.date }
    val todayDone = (byDate[today.toString()]?.waterMl ?: 0) >= goalMl
    var count = if (todayDone) 1 else 0
    var date = today.minusDays(1)
    while ((byDate[date.toString()]?.waterMl ?: 0) >= goalMl) {
        count++
        date = date.minusDays(1)
    }
    return count
}

/** Короткая оценка сна для кольца на главном экране. */
fun sleepVerdict(hours: Float): String = when {
    hours == 0f -> "Не отмечен"
    hours < 6f -> "Мало"
    hours < SLEEP_GOAL_HOURS -> "Почти норма"
    hours <= 9f -> "Отлично"
    else -> "Много"
}
