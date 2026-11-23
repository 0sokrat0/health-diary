package com.example.healthdiary.core.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.healthdiary.core.domain.model.Medicine
import com.example.healthdiary.core.domain.model.NotificationKind
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit

private val WATER_PERIOD = Duration.ofHours(3)
private val DAY = Duration.ofDays(1)
private val WEEK = Duration.ofDays(7)

object NotificationScheduler {
    fun scheduleAll(context: Context) {
        plan(context, NotificationKind.WATER, WATER_PERIOD, Duration.ZERO)
        plan(context, NotificationKind.MOOD, DAY, untilNext(LocalTime.of(20, 0)))
        plan(context, NotificationKind.BEDTIME, DAY, untilNext(LocalTime.of(22, 0)))
        plan(context, NotificationKind.MORNING, DAY, untilNext(LocalTime.of(8, 30)))
        plan(
            context,
            NotificationKind.WEEKLY,
            WEEK,
            untilNext(LocalTime.of(19, 0), DayOfWeek.SUNDAY),
        )
    }

    fun scheduleMedicine(context: Context, medicine: Medicine) {
        val request =
            PeriodicWorkRequestBuilder<NotificationWorker>(DAY.toMillis(), TimeUnit.MILLISECONDS)
                .setInitialDelay(
                    untilNext(LocalTime.parse(medicine.time)).toMillis(),
                    TimeUnit.MILLISECONDS,
                )
                .setInputData(
                    workDataOf(
                        NotificationWorker.KIND to NotificationKind.MEDICINE.name,
                        NotificationWorker.MEDICINE_ID to medicine.id,
                        NotificationWorker.MEDICINE_NAME to medicine.name,
                    )
                )
                .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                "medicine_${medicine.id}",
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
    }

    fun cancelMedicine(context: Context, id: Long) {
        WorkManager.getInstance(context).cancelUniqueWork("medicine_$id")
    }

    private fun untilNext(time: LocalTime, day: DayOfWeek? = null): Duration {
        val now = LocalDateTime.now()
        val first =
            now.toLocalDate()
                .let { if (day == null) it else it.with(TemporalAdjusters.nextOrSame(day)) }
                .atTime(time)
        return Duration.between(
            now,
            if (first.isAfter(now)) first else first.plus(if (day == null) DAY else WEEK),
        )
    }

    private fun plan(context: Context, kind: NotificationKind, period: Duration, delay: Duration) {
        val request =
            PeriodicWorkRequestBuilder<NotificationWorker>(period.toMillis(), TimeUnit.MILLISECONDS)
                .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
                .setInputData(workDataOf(NotificationWorker.KIND to kind.name))
                .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                "notify_${kind.name}",
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
    }
}
