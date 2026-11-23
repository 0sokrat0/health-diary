package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.model.ChatMessage
import com.example.healthdiary.domain.model.MedicineRow
import com.example.healthdiary.domain.repository.AiAdvisor
import com.example.healthdiary.domain.repository.HealthRepository
import com.example.healthdiary.domain.rules.ChatSnapshot
import com.example.healthdiary.domain.rules.bmi
import com.example.healthdiary.domain.rules.chatContext
import java.time.LocalDateTime
import kotlinx.coroutines.flow.first

private const val CONTEXT_DAYS = 7

class SendChatMessage(
    private val repository: HealthRepository,
    private val advisor: AiAdvisor,
) {
    suspend operator fun invoke(history: List<ChatMessage>): String {
        val takenToday = repository.takenToday.first()
        val snapshot =
            ChatSnapshot(
                days = repository.lastDays(CONTEXT_DAYS),
                bmi = bmi(repository.lastWeightKg(), repository.heightCm.value),
                heightCm = repository.heightCm.value,
                medicines = repository.allMedicines().map { MedicineRow(it, it.id in takenToday) },
                now = LocalDateTime.now(),
            )
        return advisor.chat(chatContext(snapshot), history)
    }
}
