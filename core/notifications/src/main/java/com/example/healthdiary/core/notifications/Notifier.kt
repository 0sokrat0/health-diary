package com.example.healthdiary.core.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.healthdiary.core.data.NotificationKind

private const val APP_TITLE = "Дневник воды и сна"

/** Показывает уведомления: у каждого вида свой канал, чтобы их можно было настроить по отдельности в системе. */
object Notifier {
    private fun id(kind: NotificationKind) = kind.ordinal + 1

    /** Уведомление вида [kind] с текстом и кнопками действий; повторное заменяет предыдущее такого же вида. */
    fun show(context: Context, kind: NotificationKind, text: String) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(kind.name, kind.label, NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(
            context, 0, context.packageManager.getLaunchIntentForPackage(context.packageName), PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = Notification.Builder(context, kind.name)
            .setSmallIcon(R.drawable.ic_water)
            .setContentTitle(if (kind == NotificationKind.GOAL) "Норма выполнена!" else APP_TITLE)
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
        actions(context, kind).forEach(builder::addAction)
        manager.notify(id(kind), builder.build())
    }

    fun cancel(context: Context, kind: NotificationKind) =
        context.getSystemService(NotificationManager::class.java).cancel(id(kind))

    /** Кнопки под текстом: вода добавляется в один тап, настроение выбирается в один тап. */
    private fun actions(context: Context, kind: NotificationKind): List<Notification.Action> = when (kind) {
        NotificationKind.WATER -> listOf(250, 500).map { action(context, kind, "+$it мл", ActionReceiver.WATER, it) }
        NotificationKind.MOOD -> listOf("Плохо" to 1, "Нормально" to 3, "Отлично" to 5).map { (label, level) -> action(context, kind, label, ActionReceiver.MOOD, level) }
        else -> emptyList()
    }

    private fun action(context: Context, kind: NotificationKind, label: String, type: String, value: Int): Notification.Action {
        val intent = Intent(context, ActionReceiver::class.java)
            .setAction("$type:$value")
            .putExtra(ActionReceiver.TYPE, type).putExtra(ActionReceiver.VALUE, value).putExtra(ActionReceiver.KIND, kind.name)
        val pending = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return Notification.Action.Builder(null, label, pending).build()
    }
}
