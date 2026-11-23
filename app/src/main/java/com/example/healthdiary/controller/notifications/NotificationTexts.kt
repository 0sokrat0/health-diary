package com.example.healthdiary.controller.notifications

import com.example.healthdiary.app.AppGraph
import com.example.healthdiary.entity.NotificationKind
import com.example.healthdiary.entity.WATER_GOAL_ML
import com.example.healthdiary.usecase.adviceFor
import com.example.healthdiary.usecase.aiText
import com.example.healthdiary.usecase.bedtimePrompt
import com.example.healthdiary.usecase.morningPrompt
import com.example.healthdiary.usecase.reminderPrompt
import com.example.healthdiary.usecase.weekReport
import java.time.LocalTime

private val WATER_HOURS = 9..21

private suspend fun smart(rule: String, request: suspend () -> String): String =
    aiText(request) ?: rule

suspend fun textFor(kind: NotificationKind, graph: AppGraph): String? {
    val repository = graph.repository
    val today = repository.today()
    return when (kind) {
        NotificationKind.WATER -> {
            val hour = LocalTime.now().hour
            if (hour !in WATER_HOURS || today.waterMl >= WATER_GOAL_ML) null
            else smart(adviceFor(today).first()) { graph.advisor.ask(reminderPrompt(today, hour)) }
        }
        NotificationKind.MOOD ->
            if (today.mood != 0) null
            else "Как вы себя чувствуете сегодня? Отметьте одним касанием."
        NotificationKind.BEDTIME ->
            smart("Пора готовиться ко сну: норма 7-9 часов.") {
                graph.advisor.ask(bedtimePrompt(today))
            }
        NotificationKind.MORNING -> {
            val yesterday = repository.yesterday()
            smart(
                yesterday?.let {
                    "Вчера вы выпили ${it.waterMl} мл воды и спали ${it.sleepHours} ч."
                } ?: "Доброе утро! Вчера записей не было, начните день со стакана воды."
            ) {
                graph.advisor.ask(morningPrompt(yesterday))
            }
        }
        NotificationKind.WEEKLY -> weekReport(repository.week())
        NotificationKind.GOAL,
        NotificationKind.MEDICINE -> null
    }
}
