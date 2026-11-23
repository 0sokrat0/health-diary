package com.example.healthdiary.core.domain.rules

import com.example.healthdiary.core.domain.model.Day

val SYMPTOM_TAGS = listOf("Голова", "Усталость", "Спина", "Живот", "Горло", "Насморк", "Давление")

fun Day.symptomList(): List<String> = symptoms.split(',').filter { it.isNotBlank() }

fun Day.withSymptomToggled(tag: String): Day {
    val tags = symptomList()
    return copy(symptoms = (if (tag in tags) tags - tag else tags + tag).joinToString(","))
}
