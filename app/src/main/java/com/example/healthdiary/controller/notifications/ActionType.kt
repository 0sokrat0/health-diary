package com.example.healthdiary.controller.notifications

import com.example.healthdiary.entity.NotificationKind

enum class ActionType(val kind: NotificationKind) {
    WATER(NotificationKind.WATER),
    MOOD(NotificationKind.MOOD),
    MEDICINE(NotificationKind.MEDICINE),
}
