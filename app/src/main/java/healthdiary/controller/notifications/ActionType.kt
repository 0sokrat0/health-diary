package healthdiary.controller.notifications

import healthdiary.entity.NotificationKind

enum class ActionType(val kind: NotificationKind) {
    WATER(NotificationKind.WATER),
    MOOD(NotificationKind.MOOD),
    MEDICINE(NotificationKind.MEDICINE),
}
