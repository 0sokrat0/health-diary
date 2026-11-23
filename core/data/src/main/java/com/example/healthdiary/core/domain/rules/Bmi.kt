package com.example.healthdiary.core.domain.rules

fun bmi(weightKg: Float, heightCm: Int): Float =
    if (weightKg <= 0f || heightCm <= 0) 0f else weightKg / ((heightCm / 100f) * (heightCm / 100f))

fun normalWeightRange(heightCm: Int): ClosedFloatingPointRange<Float> {
    val squared = (heightCm / 100f) * (heightCm / 100f)
    return 18.5f * squared..25f * squared
}

fun bmiCategory(bmi: Float) =
    when {
        bmi == 0f -> "нет данных"
        bmi < 18.5f -> "дефицит массы"
        bmi < 25f -> "норма"
        bmi < 30f -> "избыточная масса"
        else -> "ожирение"
    }
