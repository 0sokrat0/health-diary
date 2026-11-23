package com.example.healthdiary.core.data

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
        " Расшифруй, что эти цифры значат для самочувствия, " +
        "и дай совет на остаток дня в двух-трёх предложениях."

fun weekPrompt(week: List<Day>) =
    "Мои записи за последние дни:\n${week.joinToString("\n") { it.describe() }}\n" +
        "Расшифруй эти данные: найди закономерности между сном, водой, шагами, кофе " +
        "и самочувствием и дай один конкретный совет. Три-четыре предложения."

fun reminderPrompt(day: Day, hour: Int) =
    "Сейчас $hour:00. Данные дня: ${day.describe()}. " +
        "Напиши одно дружелюбное напоминание выпить воды, не длиннее 120 символов, без эмодзи."

fun morningPrompt(yesterday: Day?) =
    "Утреннее сообщение. " +
        (yesterday?.let { "Вчера: ${it.describe()}." } ?: "Вчера записей не было.") +
        " Напиши одно бодрое сообщение до 150 символов: " +
        "подведи итог и пожелай хорошего дня, без эмодзи."

fun bedtimePrompt(day: Day) =
    "Сейчас вечер, пора готовиться ко сну. Сегодня: ${day.describe()}. " +
        "Напиши одно спокойное напоминание лечь спать вовремя до 150 символов, без эмодзи."

fun correlationPrompt(days: List<Day>) =
    "Мои записи за последние дни:\n${days.joinToString("\n") { it.describe() }}\n" +
        "Найди, что чаще совпадает с симптомами и низким самочувствием: сон, вода, кофе, шаги. " +
        "Если данных мало, так и скажи. Три-четыре предложения, без диагнозов, " +
        "в конце напомни, что это не медицинский совет."
