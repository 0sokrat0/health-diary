package com.example.healthdiary.core.data

const val WATER_GOAL_ML = 2000
const val SLEEP_GOAL_HOURS = 7f
const val STEPS_GOAL = 8000
const val COFFEE_LIMIT = 3
const val LOW_MOOD = 2

/** Рекомендации по записи за день: простые правила, без обращения к сети. */
fun adviceFor(day: Day): List<String> = buildList {
    if (day.waterMl < WATER_GOAL_ML) add("До нормы осталось выпить ${WATER_GOAL_ML - day.waterMl} мл воды из $WATER_GOAL_ML мл.")
    if (day.sleepHours == 0f) add("Отметьте, сколько вы спали.")
    else if (day.sleepHours < SLEEP_GOAL_HOURS) add("Сон меньше ${SLEEP_GOAL_HOURS.toInt()} часов: сегодня лягте пораньше.")
    if (day.steps in 1 until STEPS_GOAL / 2) add("Мало движения: пройдитесь 20 минут пешком.")
    if (day.coffee > COFFEE_LIMIT) add("Кофе уже ${day.coffee} чашки: лучше заменить следующую водой.")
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

/** Текст недели для отправки в мессенджер: по строке на день и средние значения. */
fun weekReport(week: List<Day>): String {
    if (week.isEmpty()) return "В дневнике воды и сна пока нет записей."
    val lines = week.joinToString("\n") {
        "${it.date}: вода ${it.waterMl} мл, сон ${it.sleepHours} ч, шаги ${it.steps}, кофе ${it.coffee}, самочувствие ${if (it.mood == 0) "-" else "${it.mood}/5"}"
    }
    return "Моя неделя в дневнике воды и сна\n$lines\nВ среднем воды ${week.map { it.waterMl }.average().toInt()} мл в день"
}
