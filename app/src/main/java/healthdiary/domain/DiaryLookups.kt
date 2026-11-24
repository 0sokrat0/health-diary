package healthdiary.domain

import healthdiary.data.DiaryRepository
import healthdiary.data.model.Day
import healthdiary.data.model.todayOrEmpty
import healthdiary.data.model.yesterdayOrNull
import kotlinx.coroutines.flow.first

fun List<Day>.lastWeightKg(): Float = firstOrNull { it.weightKg > 0f }?.weightKg ?: 0f

suspend fun DiaryRepository.today(): Day = recentDays.first().todayOrEmpty()

suspend fun DiaryRepository.yesterday(): Day? = recentDays.first().yesterdayOrNull()

suspend fun DiaryRepository.week(): List<Day> = recentDays.first().reversed()

suspend fun DiaryRepository.lastDays(count: Int): List<Day> = history.first().take(count).reversed()

suspend fun DiaryRepository.lastWeightKg(): Float = history.first().lastWeightKg()
