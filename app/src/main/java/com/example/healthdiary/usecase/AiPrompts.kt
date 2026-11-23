package com.example.healthdiary.usecase

import com.example.healthdiary.entity.Day
import com.example.healthdiary.entity.bmi
import com.example.healthdiary.entity.bmiCategory

internal fun Day.describe() = buildString {
    append(
        "$date: вода $waterMl мл, сон $sleepHours ч, шаги $steps, кофе $coffee чашек, " +
            "самочувствие ${if (mood == 0) "не отмечено" else "$mood из 5"}"
    )
    if (pulse > 0) append(", пульс $pulse")
    if (workoutMin > 0) append(", тренировка $workoutMin мин")
    if (weightKg > 0f) append(", вес $weightKg кг")
    if (symptoms.isNotBlank()) append(", симптомы: $symptoms")
    if (note.isNotBlank()) append(", заметка: $note")
}

fun todayPrompt(day: Day, bmi: Float) =
    "Мои записи за сегодня. ${day.describe()}." +
        (if (bmi > 0f) " ИМТ ${"%.1f".format(bmi)} (${bmiCategory(bmi)})." else "") +
        " Скажи, что эти цифры значат для самочувствия, назови самое слабое место дня " +
        "и дай мини-челлендж на остаток дня, который можно выполнить за час. " +
        "Не больше трёх предложений, до 40 слов."

fun weekPrompt(week: List<Day>) =
    "Мои записи за последние дни:\n${week.joinToString("\n") { it.describe() }}\n" +
        "Найди неочевидную закономерность между сном, водой, шагами, кофе и самочувствием, " +
        "подкрепи её цифрами из записей и дай один эксперимент на завтра. " +
        "Не больше трёх предложений, до 50 слов."

fun reminderPrompt(day: Day, hour: Int) =
    "Сейчас $hour:00. Данные дня: ${day.describe()}. " +
        "Напиши пуш-уведомление про воду: назови, сколько мл осталось до нормы, " +
        "предложи выпить конкретный объём прямо сейчас, тон лёгкий, до 120 символов, без эмодзи."

fun morningPrompt(yesterday: Day?) =
    "Утреннее уведомление. " +
        (yesterday?.let { "Вчера: ${it.describe()}." } ?: "Вчера записей не было.") +
        " Похвали за самое удачное вчера или мягко подколи за самое слабое, " +
        "затем дай одну цель на сегодня. До 150 символов, без эмодзи."

fun bedtimePrompt(day: Day) =
    "Сейчас вечер. Сегодня: ${day.describe()}. " +
        "Напиши спокойное уведомление перед сном: учти, сколько кофе и шагов было сегодня, " +
        "предложи один ритуал на 10 минут для засыпания. До 150 символов, без эмодзи."

fun correlationPrompt(days: List<Day>) =
    "Мои записи за последние дни:\n${days.joinToString("\n") { it.describe() }}\n" +
        "Найди, что чаще совпадает с симптомами и низким самочувствием: сон, вода, кофе, шаги. " +
        "Если данных мало, так и скажи. Не больше трёх предложений, до 50 слов, без диагнозов, " +
        "в конце напомни, что это не медицинский совет."
