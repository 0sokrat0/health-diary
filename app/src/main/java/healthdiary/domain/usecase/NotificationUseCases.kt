package healthdiary.domain.usecase

import healthdiary.data.AiRepository
import healthdiary.data.DiaryRepository
import healthdiary.data.model.Day
import healthdiary.data.model.WATER_GOAL_ML
import healthdiary.domain.NotificationKind
import healthdiary.domain.adviceFor
import healthdiary.domain.bedtimePrompt
import healthdiary.domain.morningPrompt
import healthdiary.domain.reminderPrompt
import healthdiary.domain.suspendRunCatching
import healthdiary.domain.today
import healthdiary.domain.week
import healthdiary.domain.weekReport
import healthdiary.domain.yesterday
import java.time.LocalTime

private val WATER_HOURS = 9..21

class GetNotificationTextUseCase(
    private val diary: DiaryRepository,
    private val ai: AiRepository,
) {
    suspend operator fun invoke(kind: NotificationKind): String? {
        val today = diary.today()
        return when (kind) {
            NotificationKind.WATER -> water(today)
            NotificationKind.MOOD ->
                if (today.mood != 0) null
                else "Как вы себя чувствуете сегодня? Отметьте одним касанием."
            NotificationKind.BEDTIME ->
                ask { bedtimePrompt(today) } ?: "Пора готовиться ко сну: норма 7-9 часов."
            NotificationKind.MORNING -> morning()
            NotificationKind.WEEKLY -> weekReport(diary.week())
            NotificationKind.GOAL,
            NotificationKind.MEDICINE -> null
        }
    }

    private suspend fun water(today: Day): String? {
        val hour = LocalTime.now().hour
        if (hour !in WATER_HOURS || today.waterMl >= WATER_GOAL_ML) return null
        return ask { reminderPrompt(today, hour) } ?: adviceFor(today).first()
    }

    private suspend fun morning(): String {
        val yesterday = diary.yesterday()
        return ask { morningPrompt(yesterday) }
            ?: yesterday?.let {
                "Вчера вы выпили ${it.waterMl} мл воды и спали ${it.sleepHours} ч."
            }
            ?: "Доброе утро! Вчера записей не было, начните день со стакана воды."
    }

    private suspend fun ask(prompt: () -> String): String? = suspendRunCatching {
        ai.ask(prompt())
    }
        .getOrNull()
}
