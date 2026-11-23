package healthdiary.ui.notifications

import healthdiary.app.HealthDiaryApp
import healthdiary.app.graph
import healthdiary.domain.Day
import healthdiary.domain.NotificationKind
import healthdiary.domain.WATER_GOAL_ML
import healthdiary.domain.adviceFor
import healthdiary.domain.weekReport
import java.time.LocalTime

private val WATER_HOURS = 9..21

suspend fun textFor(kind: NotificationKind, graph: HealthDiaryApp): String? {
    val today = graph.diary.today()
    return when (kind) {
        NotificationKind.WATER -> {
            val hour = LocalTime.now().hour
            if (hour !in WATER_HOURS || today.waterMl >= WATER_GOAL_ML) {
                null
            } else {
                graph.coach.waterReminder(today, hour) ?: adviceFor(today).first()
            }
        }
        NotificationKind.MOOD ->
            if (today.mood != 0) null
            else "Как вы себя чувствуете сегодня? Отметьте одним касанием."
        NotificationKind.BEDTIME ->
            graph.coach.bedtimeReminder(today) ?: "Пора готовиться ко сну: норма 7-9 часов."
        NotificationKind.MORNING -> {
            val yesterday = graph.diary.yesterday()
            graph.coach.morningReminder(yesterday) ?: morningFallback(yesterday)
        }
        NotificationKind.WEEKLY -> weekReport(graph.diary.week())
        NotificationKind.GOAL,
        NotificationKind.MEDICINE -> null
    }
}

private fun morningFallback(yesterday: Day?): String =
    yesterday?.let { "Вчера вы выпили ${it.waterMl} мл воды и спали ${it.sleepHours} ч." }
        ?: "Доброе утро! Вчера записей не было, начните день со стакана воды."
