package com.example.healthdiary.core.data

private const val WATER_POINTS = 30
private const val SLEEP_POINTS = 30
private const val STEPS_POINTS = 20
private const val MOOD_POINTS = 20
private const val COFFEE_PENALTY_PER_CUP = 5
private const val MAX_COFFEE_PENALTY = 10
private const val MAX_SCORE = 100

/** Индекс дня от 0 до 100: вода, сон, шаги и самочувствие дают очки до нормы, лишний кофе отнимает до 10. */
fun healthScore(day: Day): Int {
    fun part(value: Float, goal: Float, points: Int) = (value / goal).coerceIn(0f, 1f) * points
    val score = part(day.waterMl.toFloat(), WATER_GOAL_ML.toFloat(), WATER_POINTS) +
        part(day.sleepHours, SLEEP_GOAL_HOURS, SLEEP_POINTS) +
        part(day.steps.toFloat(), STEPS_GOAL.toFloat(), STEPS_POINTS) +
        part(day.mood.toFloat(), 5f, MOOD_POINTS) -
        ((day.coffee - COFFEE_LIMIT) * COFFEE_PENALTY_PER_CUP).coerceIn(0, MAX_COFFEE_PENALTY)
    return score.toInt().coerceIn(0, MAX_SCORE)
}

/** Словесная оценка индекса дня. */
fun scoreVerdict(score: Int) = when {
    score >= 80 -> "Отлично"
    score >= 60 -> "Хорошо"
    score >= 40 -> "Средне"
    else -> "Можно лучше"
}

/** Индекс массы тела; 0, если вес или рост не заданы. */
fun bmi(weightKg: Float, heightCm: Int): Float = if (weightKg <= 0f || heightCm <= 0) 0f else weightKg / ((heightCm / 100f) * (heightCm / 100f))

/** Диапазон нормального веса для роста: ИМТ от 18,5 до 25. */
fun normalWeightRange(heightCm: Int): ClosedFloatingPointRange<Float> {
    val squared = (heightCm / 100f) * (heightCm / 100f)
    return 18.5f * squared..25f * squared
}

/** Категория ИМТ по шкале ВОЗ для взрослых. */
fun bmiCategory(bmi: Float) = when {
    bmi == 0f -> "нет данных"
    bmi < 18.5f -> "дефицит массы"
    bmi < 25f -> "норма"
    bmi < 30f -> "избыточная масса"
    else -> "ожирение"
}

/** Теги симптомов для быстрого выбора. */
val SYMPTOM_TAGS = listOf("Голова", "Усталость", "Спина", "Живот", "Горло", "Насморк", "Давление")

/** Выбранные теги симптомов дня. */
fun Day.symptomList(): List<String> = symptoms.split(',').filter { it.isNotBlank() }
