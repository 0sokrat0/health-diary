package healthdiary.domain

import healthdiary.data.AiAdvisor
import healthdiary.data.HealthRepository
import healthdiary.model.ChatMessage
import healthdiary.model.Day
import healthdiary.model.MedicineRow
import healthdiary.model.bmi
import java.time.LocalDateTime
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.first

private const val CORRELATION_DAYS = 30
private const val MIN_CORRELATION_DAYS = 3
private const val CHAT_CONTEXT_DAYS = 7

class CoachUseCase(private val repo: HealthRepository, private val ai: AiAdvisor) {
    suspend fun todayInsight(): String? =
        cached("today") {
            val day = repo.today()
            val weight = day.weightKg.takeIf { it > 0f } ?: repo.lastWeightKg()
            ai.ask(todayPrompt(day, bmi(weight, repo.heightCm.value)))
        }

    suspend fun weekInsight(): String? =
        cached("week") {
            val days = repo.week()
            check(days.isNotEmpty()) { "Нет записей для разбора" }
            ai.ask(weekPrompt(days))
        }

    suspend fun correlationInsight(): String? =
        cached("correlations") {
            val days = repo.lastDays(CORRELATION_DAYS)
            check(days.size >= MIN_CORRELATION_DAYS) { "Мало записей для поиска связей" }
            ai.ask(correlationPrompt(days))
        }

    suspend fun chat(history: List<ChatMessage>): String? = quietly {
        val takenToday = repo.takenToday.first()
        val snapshot =
            ChatSnapshot(
                days = repo.lastDays(CHAT_CONTEXT_DAYS),
                bmi = bmi(repo.lastWeightKg(), repo.heightCm.value),
                heightCm = repo.heightCm.value,
                medicines = repo.allMedicines().map { MedicineRow(it, it.id in takenToday) },
                now = LocalDateTime.now(),
            )
        ai.chat(chatContext(snapshot), history)
    }

    suspend fun waterReminder(day: Day, hour: Int): String? = quietly {
        ai.ask(reminderPrompt(day, hour))
    }

    suspend fun bedtimeReminder(day: Day): String? = quietly { ai.ask(bedtimePrompt(day)) }

    suspend fun morningReminder(yesterday: Day?): String? = quietly {
        ai.ask(morningPrompt(yesterday))
    }

    private suspend fun cached(key: String, request: suspend () -> String): String? =
        repo.cachedInsight(key) ?: quietly(request)?.also { repo.cacheInsight(key, it) }

    private suspend fun quietly(request: suspend () -> String): String? =
        try {
            request()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
}
