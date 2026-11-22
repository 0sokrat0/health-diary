package com.example.healthdiary.core.data

/** Виды уведомлений, которые приложение присылает само: название канала в системных настройках. */
enum class NotificationKind(val label: String) {
    WATER("Напоминания о воде"),
    MOOD("Как самочувствие"),
    BEDTIME("Пора спать"),
    MORNING("Итог вчерашнего дня"),
    WEEKLY("Итоги недели"),
    GOAL("Норма воды выполнена"),
    MEDICINE("Лекарства и витамины"),
}
