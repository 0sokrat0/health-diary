package com.example.healthdiary.controller.notifications

import com.example.healthdiary.app.HealthDiaryApp
import com.example.healthdiary.app.graph
import com.example.healthdiary.entity.Day
import com.example.healthdiary.entity.NotificationKind
import com.example.healthdiary.entity.WATER_GOAL_ML
import com.example.healthdiary.usecase.adviceFor
import com.example.healthdiary.usecase.weekReport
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
