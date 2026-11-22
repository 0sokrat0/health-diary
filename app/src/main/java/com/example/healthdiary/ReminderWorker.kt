package com.example.healthdiary

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.healthdiary.core.data.AiState
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.data.WATER_GOAL_ML
import com.example.healthdiary.core.data.adviceFor
import com.example.healthdiary.core.data.aiState
import java.time.LocalTime

private const val CHANNEL_ID = "water_reminders"
private const val NOTIFICATION_ID = 1
private val REMINDER_HOURS = 9..21

/** Раз в несколько часов днём напоминает про воду; текст пишет нейросеть, а без ключа или сети берётся совет по правилам. */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val repository = HealthRepository.get(applicationContext as Application)
        val hour = LocalTime.now().hour
        val day = repository.today()
        if (hour !in REMINDER_HOURS || day.waterMl >= WATER_GOAL_ML) return Result.success()

        val text = (aiState { repository.reminder(hour) } as? AiState.Done)?.text ?: adviceFor(day).first()
        show(text)
        return Result.success()
    }

    private fun show(text: String) {
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Напоминания о воде", NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(applicationContext, 0, Intent(applicationContext, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water)
            .setContentTitle("Дневник воды и сна")
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }
}
