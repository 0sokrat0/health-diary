package com.example.healthdiary.core.data

import android.app.Application
import android.content.Context
import androidx.room.Room
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Единственный источник данных для всех экранов: записи по дням в Room, признак приветствия в SharedPreferences. */
class HealthRepository private constructor(app: Application) {
    private val dao = Room.databaseBuilder(app, AppDatabase::class.java, "health.db").build().dayDao()
    private val prefs = app.getSharedPreferences("health", Context.MODE_PRIVATE)
    private val lock = Mutex()
    private val _onboarded = MutableStateFlow(prefs.getBoolean("onboarded", false))

    private val _apiKey = MutableStateFlow(prefs.getString("apiKey", "") ?: "")
    private val ai = OpenRouterClient { _apiKey.value }

    /** Ключ OpenRouter, который пользователь ввёл в приложении. */
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    fun saveApiKey(key: String) {
        _apiKey.value = key.trim()
        prefs.edit().putString("apiKey", _apiKey.value).apply()
    }

    /** Запись за сегодня. */
    suspend fun today(): Day = days.first().todayOrEmpty()

    suspend fun todayAdvice() = ai.ask(todayPrompt(today()))
    suspend fun weekInsight() = ai.ask(weekPrompt(days.first().reversed()))
    suspend fun reminder(hour: Int) = ai.ask(reminderPrompt(today(), hour))

    /** Последние семь записей, новые первыми. */
    val days: Flow<List<Day>> = dao.lastWeek()
    val onboarded: StateFlow<Boolean> = _onboarded.asStateFlow()

    /** Все записи, новые первыми: журнал. */
    val history: Flow<List<Day>> = dao.all()

    /** Читает запись за день и пишет обратно под замком: быстрые нажатия подряд не затирают друг друга. */
    suspend fun changeDay(date: String, update: (Day) -> Day) = lock.withLock {
        dao.save(update(dao.find(date) ?: Day(date)))
    }

    suspend fun changeToday(update: (Day) -> Day) = changeDay(LocalDate.now().toString(), update)

    /** Записывает день целиком, как его отредактировал пользователь. */
    suspend fun saveDay(day: Day) = lock.withLock { dao.save(day) }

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
