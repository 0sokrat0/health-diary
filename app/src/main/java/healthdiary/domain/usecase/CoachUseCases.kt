package healthdiary.domain.usecase

import healthdiary.data.AiRepository
import healthdiary.data.DiaryRepository
import healthdiary.data.InsightRepository
import healthdiary.data.MedicineRepository
import healthdiary.data.ProfileRepository
import healthdiary.data.model.ChatMessage
import healthdiary.data.model.bmi
import healthdiary.data.todayDate
import healthdiary.domain.ChatSnapshot
import healthdiary.domain.MedicineRow
import healthdiary.domain.chatContext
import healthdiary.domain.chatSuggestions
import healthdiary.domain.correlationPrompt
import healthdiary.domain.lastDays
import healthdiary.domain.lastWeightKg
import healthdiary.domain.suspendRunCatching
import healthdiary.domain.today
import healthdiary.domain.todayPrompt
import healthdiary.domain.week
import healthdiary.domain.weekPrompt
import java.time.LocalDateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val CORRELATION_DAYS = 30
private const val MIN_CORRELATION_DAYS = 3
private const val CHAT_CONTEXT_DAYS = 7
private const val SUGGESTION_DAYS = 7

private suspend fun InsightRepository.cachedOrFetch(
    key: String,
    request: suspend () -> String,
): Result<String> {
    cached(key)?.let {
        return Result.success(it)
    }
    return suspendRunCatching(request).onSuccess { save(key, it) }
}

class GetTodayInsightUseCase(
    private val diary: DiaryRepository,
    private val profile: ProfileRepository,
    private val insights: InsightRepository,
    private val ai: AiRepository,
) {
    suspend operator fun invoke(): Result<String> =
        insights.cachedOrFetch("today_${todayDate()}") {
            val day = diary.today()
            val weight = day.weightKg.takeIf { it > 0f } ?: diary.lastWeightKg()
            ai.ask(todayPrompt(day, bmi(weight, profile.heightCm.value)))
        }
}

class GetWeekInsightUseCase(
    private val diary: DiaryRepository,
    private val insights: InsightRepository,
    private val ai: AiRepository,
) {
    suspend operator fun invoke(): Result<String> =
        insights.cachedOrFetch("week") {
            val days = diary.week()
            check(days.isNotEmpty()) { "Нет записей для разбора" }
            ai.ask(weekPrompt(days))
        }
}

class GetCorrelationInsightUseCase(
    private val diary: DiaryRepository,
    private val insights: InsightRepository,
    private val ai: AiRepository,
) {
    suspend operator fun invoke(): Result<String> =
        insights.cachedOrFetch("correlations") {
            val days = diary.lastDays(CORRELATION_DAYS)
            check(days.size >= MIN_CORRELATION_DAYS) { "Мало записей для поиска связей" }
            ai.ask(correlationPrompt(days))
        }
}

class SendChatMessageUseCase(
    private val diary: DiaryRepository,
    private val medicines: MedicineRepository,
    private val profile: ProfileRepository,
    private val ai: AiRepository,
) {
    suspend operator fun invoke(history: List<ChatMessage>): Result<String> = suspendRunCatching {
        val takenToday = medicines.takenToday().first()
        val heightCm = profile.heightCm.value
        val snapshot =
            ChatSnapshot(
                today = diary.today(),
                days = diary.lastDays(CHAT_CONTEXT_DAYS),
                bmi = bmi(diary.lastWeightKg(), heightCm),
                heightCm = heightCm,
                medicines = medicines.all().map { MedicineRow(it, it.id in takenToday) },
                now = LocalDateTime.now(),
            )
        ai.chat(chatContext(snapshot), history)
    }
}

class ObserveChatSuggestionsUseCase(private val diary: DiaryRepository) {
    operator fun invoke(): Flow<List<String>> =
        diary.history.map { chatSuggestions(it.take(SUGGESTION_DAYS).reversed()) }
}
