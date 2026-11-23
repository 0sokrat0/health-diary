package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.AiAdvisor
import com.example.healthdiary.core.domain.repository.HealthRepository
import com.example.healthdiary.core.domain.rules.correlationPrompt

private const val CORRELATION_DAYS = 30
private const val MIN_CORRELATION_DAYS = 3

class GetCorrelationInsight(
    private val repository: HealthRepository,
    private val advisor: AiAdvisor,
) {
    suspend operator fun invoke(): String {
        val days = repository.lastDays(CORRELATION_DAYS)
        check(days.size >= MIN_CORRELATION_DAYS) { "Мало записей для поиска связей" }
        return advisor.ask(correlationPrompt(days))
    }
}
