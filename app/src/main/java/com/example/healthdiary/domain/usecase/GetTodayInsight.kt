package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.repository.AiAdvisor
import com.example.healthdiary.domain.repository.HealthRepository
import com.example.healthdiary.domain.rules.bmi
import com.example.healthdiary.domain.rules.todayPrompt

class GetTodayInsight(
    private val repository: HealthRepository,
    private val advisor: AiAdvisor,
) {
    suspend operator fun invoke(): String {
        val day = repository.today()
        return advisor.ask(
            todayPrompt(
                day,
                bmi(
                    day.weightKg.takeIf { it > 0f } ?: repository.lastWeightKg(),
                    repository.heightCm.value,
                ),
            )
        )
    }
}
