package com.example.healthdiary.domain.repository

import com.example.healthdiary.domain.model.Day
import com.example.healthdiary.domain.model.Intake
import com.example.healthdiary.domain.model.Medicine
import com.example.healthdiary.domain.model.todayOrEmpty
import com.example.healthdiary.domain.rules.todayDate
import com.example.healthdiary.domain.rules.yesterdayDate
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first

interface HealthRepository {
    val days: Flow<List<Day>>
    val history: Flow<List<Day>>
    val onboarded: StateFlow<Boolean>
    val medicineList: Flow<List<Medicine>>
    val takenToday: Flow<List<Long>>
    val heightCm: StateFlow<Int>

    fun saveHeight(cm: Int)

    fun shouldAskHealthConnect(): Boolean

    fun markHealthConnectAsked()

    fun finishOnboarding()

    fun cachedInsight(key: String): String?

    fun cacheInsight(key: String, text: String)

    suspend fun changeDay(date: String, update: (Day) -> Day)

    suspend fun saveDay(day: Day)

    suspend fun addMedicine(name: String, time: String): Medicine

    suspend fun deleteMedicine(id: Long)

    suspend fun allMedicines(): List<Medicine>

    suspend fun setTaken(id: Long, taken: Boolean)

    suspend fun isTakenToday(id: Long): Boolean

    suspend fun intakes(days: Int): List<Intake>

    suspend fun collectHealth()

    suspend fun createReport(days: Int): File

    suspend fun changeToday(update: (Day) -> Day) = changeDay(todayDate(), update)

    suspend fun today(): Day = days.first().todayOrEmpty()

    suspend fun yesterday(): Day? = days.first().firstOrNull { it.date == yesterdayDate() }

    suspend fun week(): List<Day> = days.first().reversed()

    suspend fun lastWeightKg(): Float =
        history.first().firstOrNull { it.weightKg > 0f }?.weightKg ?: 0f

    suspend fun lastDays(days: Int): List<Day> = history.first().take(days).reversed()
}
