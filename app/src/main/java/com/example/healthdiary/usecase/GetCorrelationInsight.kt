package com.example.healthdiary.usecase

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
