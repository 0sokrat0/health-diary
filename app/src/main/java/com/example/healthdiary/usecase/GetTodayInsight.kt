package com.example.healthdiary.usecase

import com.example.healthdiary.entity.bmi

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
