package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.AiAdvisor
import com.example.healthdiary.core.domain.repository.HealthRepository
import com.example.healthdiary.core.domain.rules.bmi
import com.example.healthdiary.core.domain.rules.todayPrompt
import kotlinx.coroutines.flow.first

class GetTodayInsight(
    private val repository: HealthRepository,
    private val advisor: AiAdvisor,
) {
    suspend operator fun invoke(): String {
        val day = repository.today()
        val weight =
            if (day.weightKg > 0f) {
                day.weightKg
            } else {
                repository.history.first().firstOrNull { it.weightKg > 0f }?.weightKg ?: 0f
            }
        return advisor.ask(todayPrompt(day, bmi(weight, repository.heightCm.value)))
    }
}
