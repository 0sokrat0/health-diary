package healthdiary.ui.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import healthdiary.R
import healthdiary.domain.NotificationKind

private const val ACCENT_COLOR = 0xFF5B3FD9.toInt()
private const val ASSISTANT_NAME = "Люми"
private const val ID_STEP = 100
private val WATER_PORTIONS_ML = listOf(250, 500)
private val MOOD_ANSWERS = listOf("Плохо" to 1, "Нормально" to 3, "Отлично" to 5)

object Notifier {
    private fun channelName(kind: NotificationKind) =
        when (kind) {
            NotificationKind.WATER -> "Напоминания о воде"
            NotificationKind.MOOD -> "Как самочувствие"
            NotificationKind.BEDTIME -> "Пора спать"
            NotificationKind.MORNING -> "Итог вчерашнего дня"
            NotificationKind.WEEKLY -> "Итоги недели"
            NotificationKind.GOAL -> "Норма воды выполнена"
            NotificationKind.MEDICINE -> "Лекарства и витамины"
        }

    private fun title(kind: NotificationKind) =
        when (kind) {
            NotificationKind.WATER -> "Время воды"
            NotificationKind.MOOD -> "Как самочувствие?"
            NotificationKind.BEDTIME -> "Пора спать"
            NotificationKind.MORNING -> "Итог вчерашнего дня"
            NotificationKind.WEEKLY -> "Итоги недели"
            NotificationKind.GOAL -> "Норма выполнена!"
            NotificationKind.MEDICINE -> "Время принять"
        }

    private fun id(kind: NotificationKind, key: Int = 0) = kind.ordinal + 1 + key * ID_STEP

    fun show(context: Context, kind: NotificationKind, text: String, key: Int = 0) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                kind.name,
                channelName(kind),
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        )
        val open =
            PendingIntent.getActivity(
                context,
                0,
                context.packageManager.getLaunchIntentForPackage(context.packageName),
                PendingIntent.FLAG_IMMUTABLE,
            )
        val builder =
            Notification.Builder(context, kind.name)
                .setSmallIcon(R.drawable.ic_notification)
                .setLargeIcon(Icon.createWithResource(context, R.drawable.ic_notification_large))
                .setColor(ACCENT_COLOR)
                .setSubText(ASSISTANT_NAME)
                .setCategory(Notification.CATEGORY_REMINDER)
                .setContentTitle(title(kind))
                .setContentText(text)
                .setStyle(Notification.BigTextStyle().bigText(text))
                .setContentIntent(open)
                .setAutoCancel(true)
        actions(context, kind, key).forEach(builder::addAction)
        manager.notify(id(kind, key), builder.build())
    }

    fun cancel(context: Context, kind: NotificationKind, key: Int = 0) =
        context.getSystemService(NotificationManager::class.java).cancel(id(kind, key))

    private fun actions(
        context: Context,
        kind: NotificationKind,
        key: Int,
    ): List<Notification.Action> =
        when (kind) {
            NotificationKind.WATER ->
                WATER_PORTIONS_ML.map { action(context, "+$it мл", ActionType.WATER, it) }
            NotificationKind.MOOD ->
                MOOD_ANSWERS.map { (label, level) ->
                    action(context, label, ActionType.MOOD, level)
                }
            NotificationKind.MEDICINE -> listOf(action(context, "Принял", ActionType.MEDICINE, key))
            else -> emptyList()
        }

    private fun action(
        context: Context,
        label: String,
        type: ActionType,
        value: Int,
    ): Notification.Action {
        val intent =
            Intent(context, ActionReceiver::class.java)
                .setAction("${type.name}:$value")
                .putExtra(ActionReceiver.TYPE, type.name)
                .putExtra(ActionReceiver.VALUE, value)
        val pending =
            PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        return Notification.Action.Builder(null, label, pending).build()
    }
}
