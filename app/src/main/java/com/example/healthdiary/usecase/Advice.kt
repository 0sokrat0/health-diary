package com.example.healthdiary.usecase

import com.example.healthdiary.entity.COFFEE_LIMIT
import com.example.healthdiary.entity.Day
import com.example.healthdiary.entity.LOW_MOOD
import com.example.healthdiary.entity.SLEEP_GOAL_HOURS
import com.example.healthdiary.entity.STEPS_GOAL
import com.example.healthdiary.entity.WATER_GOAL_ML

fun adviceFor(day: Day): List<String> = buildList {
    if (day.waterMl < WATER_GOAL_ML) {
        add("До нормы осталось выпить ${WATER_GOAL_ML - day.waterMl} мл воды из $WATER_GOAL_ML мл.")
    }
    if (day.sleepHours == 0f) {
        add("Отметьте, сколько вы спали.")
    } else if (day.sleepHours < SLEEP_GOAL_HOURS) {
        add("Сон меньше ${SLEEP_GOAL_HOURS.toInt()} часов: сегодня лягте пораньше.")
    }
    if (day.steps in 1 until STEPS_GOAL / 2) add("Мало движения: пройдитесь 20 минут пешком.")
    if (day.coffee > COFFEE_LIMIT) {
        add("Кофе уже ${day.coffee} чашки: лучше заменить следующую водой.")
    }
    if (day.mood in 1..LOW_MOOD) {
        add("Самочувствие низкое: пройдитесь на свежем воздухе и выпейте воды.")
    }
    if (isEmpty()) add("Всё в норме, так держать.")
}

fun sleepVerdict(hours: Float): String =
    when {
        hours == 0f -> "Не отмечен"
        hours < 6f -> "Мало"
        hours < SLEEP_GOAL_HOURS -> "Почти норма"
        hours <= 9f -> "Отлично"
        else -> "Много"
    }

fun weekReport(week: List<Day>): String {
    if (week.isEmpty()) return "В дневнике воды и сна пока нет записей."
    val lines =
        week.joinToString("\n") {
            "${it.date}: вода ${it.waterMl} мл, сон ${it.sleepHours} ч, шаги ${it.steps}, " +
                "кофе ${it.coffee}, самочувствие ${if (it.mood == 0) "-" else "${it.mood}/5"}"
        }
    val averageWater = week.map { it.waterMl }.average().toInt()
    return "Моя неделя в дневнике воды и сна\n$lines\nВ среднем воды $averageWater мл в день"
}
