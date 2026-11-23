package healthdiary.ui.notifications

import healthdiary.domain.NotificationKind

enum class ActionType(val kind: NotificationKind) {
    WATER(NotificationKind.WATER),
    MOOD(NotificationKind.MOOD),
    MEDICINE(NotificationKind.MEDICINE),
}
