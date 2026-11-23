package com.example.healthdiary.controller.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.healthdiary.R
import com.example.healthdiary.entity.NotificationKind

private const val APP_TITLE = "Дневник воды и сна"
private const val ID_STEP = 100

object Notifier {
    private fun id(kind: NotificationKind, key: Int = 0) = kind.ordinal + 1 + key * ID_STEP

    fun show(context: Context, kind: NotificationKind, text: String, key: Int = 0) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(kind.name, kind.label, NotificationManager.IMPORTANCE_DEFAULT)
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
                .setSmallIcon(R.drawable.ic_water)
                .setContentTitle(
                    when (kind) {
                        NotificationKind.GOAL -> "Норма выполнена!"
                        NotificationKind.MEDICINE -> "Время принять"
                        else -> APP_TITLE
                    }
                )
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
                listOf(250, 500).map { action(context, kind, "+$it мл", ActionReceiver.WATER, it) }
            NotificationKind.MOOD ->
                listOf("Плохо" to 1, "Нормально" to 3, "Отлично" to 5).map { (label, level) ->
                    action(context, kind, label, ActionReceiver.MOOD, level)
                }
            NotificationKind.MEDICINE ->
                listOf(action(context, kind, "Принял", ActionReceiver.MED, key))
            else -> emptyList()
        }

    private fun action(
        context: Context,
        kind: NotificationKind,
        label: String,
        type: String,
        value: Int,
    ): Notification.Action {
        val intent =
            Intent(context, ActionReceiver::class.java)
                .setAction("$type:$value")
                .putExtra(ActionReceiver.TYPE, type)
                .putExtra(ActionReceiver.VALUE, value)
                .putExtra(ActionReceiver.KIND, kind.name)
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
