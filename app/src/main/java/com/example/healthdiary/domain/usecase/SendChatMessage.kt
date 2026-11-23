package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.model.ChatMessage
import com.example.healthdiary.domain.repository.AiAdvisor
import com.example.healthdiary.domain.repository.HealthRepository
import com.example.healthdiary.domain.rules.chatContext

private const val CONTEXT_DAYS = 7

class SendChatMessage(
    private val repository: HealthRepository,
    private val advisor: AiAdvisor,
) {
    suspend operator fun invoke(history: List<ChatMessage>): String {
        val days = repository.lastDays(CONTEXT_DAYS)
        return advisor.chat(chatContext(days), history)
    }
}
