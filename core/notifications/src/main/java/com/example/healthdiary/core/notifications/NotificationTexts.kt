package com.example.healthdiary.core.notifications

import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.data.NotificationKind
import com.example.healthdiary.core.data.WATER_GOAL_ML
import com.example.healthdiary.core.data.adviceFor
import com.example.healthdiary.core.data.aiText
import com.example.healthdiary.core.data.bedtimePrompt
import com.example.healthdiary.core.data.morningPrompt
import com.example.healthdiary.core.data.reminderPrompt
import com.example.healthdiary.core.data.weekReport
import java.time.LocalTime

private val WATER_HOURS = 9..21

/** Текст нейросети, а если ключа нет или запрос не удался, текст по правилам. */
private suspend fun smart(rule: String, request: suspend () -> String): String = aiText(request) ?: rule

/** Что написать в уведомлении вида [kind] прямо сейчас; null означает, что сейчас сказать нечего. */
suspend fun textFor(kind: NotificationKind, repository: HealthRepository): String? {
    val today = repository.today()
    return when (kind) {
        NotificationKind.WATER -> {
            val hour = LocalTime.now().hour
            if (hour !in WATER_HOURS || today.waterMl >= WATER_GOAL_ML) null
            else smart(adviceFor(today).first()) { repository.ask(reminderPrompt(today, hour)) }
        }
        NotificationKind.MOOD -> if (today.mood != 0) null else "Как вы себя чувствуете сегодня? Отметьте одним касанием."
        NotificationKind.BEDTIME -> smart("Пора готовиться ко сну: норма 7–9 часов.") { repository.ask(bedtimePrompt(today)) }
        NotificationKind.MORNING -> {
            val yesterday = repository.yesterday()
            smart(yesterday?.let { "Вчера вы выпили ${it.waterMl} мл воды и спали ${it.sleepHours} ч." } ?: "Доброе утро! Вчера записей не было, начните день со стакана воды.") { repository.ask(morningPrompt(yesterday)) }
        }
        NotificationKind.WEEKLY -> weekReport(repository.week())
        NotificationKind.GOAL, NotificationKind.MEDICINE -> null
    }
}
