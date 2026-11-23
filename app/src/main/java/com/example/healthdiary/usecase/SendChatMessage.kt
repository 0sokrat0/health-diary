package com.example.healthdiary.usecase

import com.example.healthdiary.entity.ChatMessage
import com.example.healthdiary.entity.MedicineRow
import com.example.healthdiary.entity.bmi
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
