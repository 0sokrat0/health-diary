package com.example.healthdiary.core.data

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.coroutines.cancellation.CancellationException

private const val SLEEP_WINDOW_START_HOUR = 18

/** Данные дня из Health Connect: источником могут быть часы, Google Fit, Fitbit и другие приложения. */
data class HealthConnectDay(val steps: Long, val sleepHours: Float, val pulse: Int, val workoutMin: Int)

/** Чтение сна, пульса, шагов и тренировок из Health Connect, если он есть и пользователь дал разрешения. */
object HealthConnectSync {
    val permissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
    )

    fun isAvailable(context: Context) = HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE

    /** Контракт запроса разрешений для Activity. */
    fun permissionContract() = PermissionController.createRequestPermissionResultContract()

    suspend fun hasPermissions(context: Context): Boolean =
        isAvailable(context) && HealthConnectClient.getOrCreate(context).permissionController.getGrantedPermissions().containsAll(permissions)

    /** Данные за сегодня; null, если Health Connect недоступен, нет разрешений или чтение не удалось. */
    suspend fun read(context: Context): HealthConnectDay? = try {
        if (!hasPermissions(context)) null else readToday(HealthConnectClient.getOrCreate(context))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    private suspend fun readToday(client: HealthConnectClient): HealthConnectDay {
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val dayStart = LocalDate.now().atStartOfDay(zone).toInstant()
        // ночной сон начинается накануне вечером, поэтому окно для сна шире
        val sleepStart = LocalDate.now().minusDays(1).atTime(LocalTime.of(SLEEP_WINDOW_START_HOUR, 0)).atZone(zone).toInstant()

        val today = client.aggregate(
            AggregateRequest(
                setOf(StepsRecord.COUNT_TOTAL, HeartRateRecord.BPM_AVG, ExerciseSessionRecord.EXERCISE_DURATION_TOTAL),
                TimeRangeFilter.between(dayStart, now),
            ),
        )
        val sleep = client.aggregate(AggregateRequest(setOf(SleepSessionRecord.SLEEP_DURATION_TOTAL), TimeRangeFilter.between(sleepStart, now)))
        return HealthConnectDay(
            steps = today[StepsRecord.COUNT_TOTAL] ?: 0,
            sleepHours = (sleep[SleepSessionRecord.SLEEP_DURATION_TOTAL]?.toMinutes() ?: 0) / 60f,
            pulse = today[HeartRateRecord.BPM_AVG]?.toInt() ?: 0,
            workoutMin = (today[ExerciseSessionRecord.EXERCISE_DURATION_TOTAL]?.toMinutes() ?: 0).toInt(),
        )
    }
}
