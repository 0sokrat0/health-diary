package com.example.healthdiary.controller.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.healthdiary.entity.Medicine
import com.example.healthdiary.entity.NotificationKind
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

private val WATER_PERIOD = Duration.ofHours(3)
private val DAY = Duration.ofDays(1)
private val WEEK = Duration.ofDays(7)
private val MOOD_TIME = LocalTime.of(20, 0)
private val BEDTIME_TIME = LocalTime.of(22, 0)
private val MORNING_TIME = LocalTime.of(8, 30)
private val WEEKLY_TIME = LocalTime.of(19, 0)

object NotificationScheduler {
    fun scheduleAll(context: Context) {
        schedule(context, NotificationKind.WATER, WATER_PERIOD, Duration.ZERO)
        schedule(context, NotificationKind.MOOD, DAY, untilNextDaily(MOOD_TIME))
        schedule(context, NotificationKind.BEDTIME, DAY, untilNextDaily(BEDTIME_TIME))
        schedule(context, NotificationKind.MORNING, DAY, untilNextDaily(MORNING_TIME))
        schedule(
            context,
            NotificationKind.WEEKLY,
            WEEK,
            untilNextWeekly(WEEKLY_TIME, DayOfWeek.SUNDAY),
        )
    }

    fun scheduleMedicine(context: Context, medicine: Medicine) {
        val data =
            workDataOf(
                NotificationWorker.KIND to NotificationKind.MEDICINE.name,
                NotificationWorker.MEDICINE_ID to medicine.id,
                NotificationWorker.MEDICINE_NAME to medicine.name,
            )
        val delay = untilNextDaily(LocalTime.parse(medicine.time))
        enqueue(context, "medicine_${medicine.id}", DAY, delay, data)
    }

    fun cancelMedicine(context: Context, id: Long) {
        WorkManager.getInstance(context).cancelUniqueWork("medicine_$id")
    }

    private fun schedule(
        context: Context,
        kind: NotificationKind,
        period: Duration,
        delay: Duration,
    ) {
        enqueue(
            context,
            "notify_${kind.name}",
            period,
            delay,
            workDataOf(NotificationWorker.KIND to kind.name),
        )
    }

    private fun enqueue(
        context: Context,
        name: String,
        period: Duration,
        delay: Duration,
        data: Data,
    ) {
        val request =
            PeriodicWorkRequestBuilder<NotificationWorker>(period)
                .setInitialDelay(delay)
                .setInputData(data)
                .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(name, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    private fun untilNextDaily(time: LocalTime): Duration =
        untilNext(LocalDate.now().atTime(time), DAY)

    private fun untilNextWeekly(time: LocalTime, day: DayOfWeek): Duration =
        untilNext(LocalDate.now().with(TemporalAdjusters.nextOrSame(day)).atTime(time), WEEK)

    private fun untilNext(first: LocalDateTime, period: Duration): Duration {
        val now = LocalDateTime.now()
        return Duration.between(now, if (first.isAfter(now)) first else first.plus(period))
    }
}
