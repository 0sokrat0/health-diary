package com.example.healthdiary.usecase

import com.example.healthdiary.entity.Day
import com.example.healthdiary.entity.healthScore
import com.example.healthdiary.entity.todayOrEmpty
import com.example.healthdiary.entity.yesterdayOrNull
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val REPORT_DAYS = 30

class DiaryUseCase(private val repo: HealthRepository) {
    fun observeToday(): Flow<Day> = repo.days.map { it.todayOrEmpty() }

    fun observeWeek(): Flow<List<Day>> = repo.days.map { it.reversed() }

    fun observeHistory(): Flow<List<Day>> = repo.history

    fun observeLastWeight(): Flow<Float> =
        repo.history.map { days -> days.firstOrNull { it.weightKg > 0f }?.weightKg ?: 0f }

    fun observeStreak(): Flow<Int> = repo.history.map(::dayStreak)

    fun observeChallenge(): Flow<Challenge> = observeToday().map(::challengeFor)

    fun observeScoreDelta(): Flow<Int?> =
        repo.days.map { days ->
            days.yesterdayOrNull()?.let { healthScore(days.todayOrEmpty()) - healthScore(it) }
        }

    suspend fun today(): Day = repo.today()

    suspend fun yesterday(): Day? = repo.yesterday()

    suspend fun week(): List<Day> = repo.week()

    suspend fun save(day: Day) = repo.saveDay(day)

    suspend fun changeToday(update: (Day) -> Day) = repo.changeToday(update)

    suspend fun collectHealth() = repo.collectHealth()

    suspend fun createReport(): File = repo.createReport(REPORT_DAYS)
}
