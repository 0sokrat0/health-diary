package com.example.healthdiary.core.data

import android.app.Application
import android.content.Context
import androidx.room.Room
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

const val DEFAULT_WEIGHT_KG = 70
const val MIN_WEIGHT_KG = 30
const val MAX_WEIGHT_KG = 200

/** Единственный источник данных для всех экранов: записи по дням в Room, вес и приветствие в SharedPreferences. */
class HealthRepository private constructor(app: Application) {
    private val dao = Room.databaseBuilder(app, AppDatabase::class.java, "health.db").build().dayDao()
    private val prefs = app.getSharedPreferences("health", Context.MODE_PRIVATE)
    private val lock = Mutex()
    private val _weightKg = MutableStateFlow(prefs.getInt("weightKg", DEFAULT_WEIGHT_KG))
    private val _onboarded = MutableStateFlow(prefs.getBoolean("onboarded", false))

    /** Последние семь записей, новые первыми. */
    val days: Flow<List<Day>> = dao.lastWeek()
    val weightKg: StateFlow<Int> = _weightKg.asStateFlow()
    val onboarded: StateFlow<Boolean> = _onboarded.asStateFlow()

    /** Читает запись за сегодня и пишет обратно под замком: быстрые нажатия подряд не затирают друг друга. */
    suspend fun changeToday(update: (Day) -> Day) = lock.withLock {
        val date = LocalDate.now().toString()
        dao.save(update(dao.find(date) ?: Day(date)))
    }

    fun changeWeight(delta: Int) {
        _weightKg.value = (_weightKg.value + delta).coerceIn(MIN_WEIGHT_KG, MAX_WEIGHT_KG)
        prefs.edit().putInt("weightKg", _weightKg.value).apply()
    }

    fun finishOnboarding() {
        _onboarded.value = true
        prefs.edit().putBoolean("onboarded", true).apply()
    }

    companion object {
        @Volatile private var instance: HealthRepository? = null

        fun get(app: Application): HealthRepository =
            instance ?: synchronized(this) { instance ?: HealthRepository(app).also { instance = it } }
    }
}
