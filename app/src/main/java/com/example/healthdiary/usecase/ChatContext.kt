package com.example.healthdiary.usecase

import com.example.healthdiary.entity.COFFEE_LIMIT
import com.example.healthdiary.entity.Day
import com.example.healthdiary.entity.MedicineRow
import com.example.healthdiary.entity.SLEEP_GOAL_HOURS
import com.example.healthdiary.entity.STEPS_GOAL
import com.example.healthdiary.entity.WATER_GOAL_ML
import com.example.healthdiary.entity.bmi
import com.example.healthdiary.entity.bmiCategory
import com.example.healthdiary.entity.healthScore
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val TREND_DAYS = 3
private const val EVENING_HOUR = 18
private const val MORNING_HOUR = 12

private enum class Metric(val label: String, val question: String) {
    Water("вода", "Как не забывать пить воду?"),
    Sleep("сон", "Как улучшить сон?"),
    Steps("шаги", "Как набрать 8000 шагов?"),
}

class ChatSnapshot(
    val days: List<Day>,
    val bmi: Float,
    val heightCm: Int,
    val medicines: List<MedicineRow>,
    val now: LocalDateTime,
)

fun chatContext(snapshot: ChatSnapshot): String {
    if (snapshot.days.isEmpty()) return "Записей пользователя пока нет."
    val today = snapshot.days.last()
    return listOfNotNull(
            momentSection(snapshot.now),
            "Нормы: вода $WATER_GOAL_ML мл, сон от ${SLEEP_GOAL_HOURS.toInt()} ч, " +
                "шаги $STEPS_GOAL, кофе до $COFFEE_LIMIT чашек.",
            bodySection(snapshot),
            "Сегодня: ${today.describe()}. Индекс дня ${healthScore(today)} из 100.",
            "Записи по дням:\n" +
                snapshot.days.joinToString("\n") { "${it.describe()}, индекс ${healthScore(it)}" },
            averagesSection(snapshot.days),
            sleepTrendSection(snapshot.days),
            medicinesSection(snapshot.medicines),
        )
        .joinToString("\n")
}

fun chatSuggestions(days: List<Day>): List<String> {
    val weakest = weakestMetric(days)?.question ?: "Что мне улучшить в первую очередь?"
    return listOf(
        weakest,
        "Что сделать сегодня вечером?",
        "Разбери мою неделю",
        "Что у меня получается лучше всего?",
    )
}

private fun momentSection(now: LocalDateTime): String {
    val date = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM, HH:mm", Locale("ru")))
    val part =
        when {
            now.hour < MORNING_HOUR -> "утро"
            now.hour < EVENING_HOUR -> "день"
            else -> "вечер"
        }
    return "Сейчас: $date ($part)."
}

private fun bodySection(snapshot: ChatSnapshot): String? {
    if (snapshot.heightCm <= 0) return null
    val bmiText =
        if (snapshot.bmi > 0f) {
            ", ИМТ ${"%.1f".format(snapshot.bmi)} (${bmiCategory(snapshot.bmi)})"
        } else {
            ""
        }
    return "Профиль: рост ${snapshot.heightCm} см$bmiText."
}

private fun averagesSection(days: List<Day>): String {
    val water = days.map { it.waterMl }.average().toInt()
    val sleep = days.filter { it.sleepHours > 0f }.map { it.sleepHours }.average()
    val steps = days.map { it.steps }.average().toInt()
    val weakest = weakestMetric(days)?.label ?: "не определено"
    return "Средние за ${days.size} дн.: вода $water мл, сон ${"%.1f".format(sleep)} ч, " +
        "шаги $steps. Слабее всего относительно нормы: $weakest."
}

private fun sleepTrendSection(days: List<Day>): String? {
    val sleeping = days.filter { it.sleepHours > 0f }
    if (sleeping.size <= TREND_DAYS) return null
    val recent = sleeping.takeLast(TREND_DAYS).map { it.sleepHours }.average()
    val before = sleeping.dropLast(TREND_DAYS).map { it.sleepHours }.average()
    return "Сон: последние $TREND_DAYS записи в среднем ${"%.1f".format(recent)} ч, " +
        "до этого ${"%.1f".format(before)} ч."
}

private fun medicinesSection(rows: List<MedicineRow>): String? {
    if (rows.isEmpty()) return null
    val list = rows.joinToString {
        "${it.medicine.name} в ${it.medicine.time} (${if (it.taken) "принят" else "ещё нет"})"
    }
    return "Лекарства сегодня: $list."
}

private fun weakestMetric(days: List<Day>): Metric? {
    if (days.isEmpty()) return null
    val shares =
        mapOf(
            Metric.Water to days.map { it.waterMl }.average() / WATER_GOAL_ML,
            Metric.Sleep to days.map { it.sleepHours }.average() / SLEEP_GOAL_HOURS,
            Metric.Steps to days.map { it.steps }.average() / STEPS_GOAL,
        )
    return shares.minByOrNull { it.value }?.key
}
