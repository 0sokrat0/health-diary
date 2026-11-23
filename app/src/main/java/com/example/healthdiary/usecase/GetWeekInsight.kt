package com.example.healthdiary.usecase

class GetWeekInsight(private val repository: HealthRepository, private val advisor: AiAdvisor) {
    suspend operator fun invoke(): String {
        val days = repository.week()
        check(days.isNotEmpty()) { "Нет записей для разбора" }
        return advisor.ask(weekPrompt(days))
    }
}
