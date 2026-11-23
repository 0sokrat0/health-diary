package com.example.healthdiary.core.domain.model

enum class NotificationKind(val label: String) {
    WATER("Напоминания о воде"),
    MOOD("Как самочувствие"),
    BEDTIME("Пора спать"),
    MORNING("Итог вчерашнего дня"),
    WEEKLY("Итоги недели"),
    GOAL("Норма воды выполнена"),
    MEDICINE("Лекарства и витамины"),
}
