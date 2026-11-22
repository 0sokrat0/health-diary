package com.example.healthdiary.core.data

const val WATER_GOAL_ML = 2000
const val SLEEP_GOAL_HOURS = 7f
const val LOW_MOOD = 2

/** Рекомендации по записи за день: простые правила, без обращения к сети. */
fun adviceFor(day: Day): List<String> = buildList {
    if (day.waterMl < WATER_GOAL_ML) add("До нормы осталось выпить ${WATER_GOAL_ML - day.waterMl} мл воды из $WATER_GOAL_ML мл.")
    if (day.sleepHours == 0f) add("Отметьте, сколько вы спали.")
    else if (day.sleepHours < SLEEP_GOAL_HOURS) add("Сон меньше ${SLEEP_GOAL_HOURS.toInt()} часов: сегодня лягте пораньше.")
    if (day.mood in 1..LOW_MOOD) add("Самочувствие низкое: пройдитесь на свежем воздухе и выпейте воды.")
    if (isEmpty()) add("Всё в норме, так держать.")
}

/** Короткая оценка сна для кольца на главном экране. */
fun sleepVerdict(hours: Float): String = when {
    hours == 0f -> "Не отмечен"
    hours < 6f -> "Мало"
    hours < SLEEP_GOAL_HOURS -> "Почти норма"
    hours <= 9f -> "Отлично"
    else -> "Много"
}
