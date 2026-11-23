package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.AiAdvisor
import com.example.healthdiary.core.domain.repository.HealthRepository
import com.example.healthdiary.core.domain.rules.weekPrompt

class GetWeekInsight(private val repository: HealthRepository, private val advisor: AiAdvisor) {
    suspend operator fun invoke(): String {
        val days = repository.week()
        check(days.isNotEmpty()) { "Нет записей для разбора" }
        return advisor.ask(weekPrompt(days))
    }
}
