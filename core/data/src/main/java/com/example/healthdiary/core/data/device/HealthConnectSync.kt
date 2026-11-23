package com.example.healthdiary.core.data.device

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

data class HealthConnectDay(
    val steps: Long,
    val sleepHours: Float,
    val pulse: Int,
    val workoutMin: Int,
)

object HealthConnectSync {
    val permissions: Set<String> =
        setOf(
            HealthPermission.getReadPermission(StepsRecord::class),
            HealthPermission.getReadPermission(SleepSessionRecord::class),
            HealthPermission.getReadPermission(HeartRateRecord::class),
            HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        )

    fun isAvailable(context: Context) =
        HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE

    fun permissionContract() = PermissionController.createRequestPermissionResultContract()

    suspend fun hasPermissions(context: Context): Boolean =
        isAvailable(context) &&
            HealthConnectClient.getOrCreate(context)
                .permissionController
                .getGrantedPermissions()
                .containsAll(permissions)

    suspend fun read(context: Context): HealthConnectDay? =
        try {
            if (!hasPermissions(context)) null
            else readToday(HealthConnectClient.getOrCreate(context))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

    private suspend fun readToday(client: HealthConnectClient): HealthConnectDay {
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val dayStart = LocalDate.now().atStartOfDay(zone).toInstant()
        val sleepStart =
            LocalDate.now()
                .minusDays(1)
                .atTime(LocalTime.of(SLEEP_WINDOW_START_HOUR, 0))
                .atZone(zone)
                .toInstant()

        val today =
            client.aggregate(
                AggregateRequest(
                    setOf(
                        StepsRecord.COUNT_TOTAL,
                        HeartRateRecord.BPM_AVG,
                        ExerciseSessionRecord.EXERCISE_DURATION_TOTAL,
                    ),
                    TimeRangeFilter.between(dayStart, now),
                )
            )
        val sleep =
            client.aggregate(
                AggregateRequest(
                    setOf(SleepSessionRecord.SLEEP_DURATION_TOTAL),
                    TimeRangeFilter.between(sleepStart, now),
                )
            )
        return HealthConnectDay(
            steps = today[StepsRecord.COUNT_TOTAL] ?: 0,
            sleepHours = (sleep[SleepSessionRecord.SLEEP_DURATION_TOTAL]?.toMinutes() ?: 0) / 60f,
            pulse = today[HeartRateRecord.BPM_AVG]?.toInt() ?: 0,
            workoutMin =
                (today[ExerciseSessionRecord.EXERCISE_DURATION_TOTAL]?.toMinutes() ?: 0).toInt(),
        )
    }
}
