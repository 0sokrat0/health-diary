package com.example.healthdiary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

const val DEFAULT_WEIGHT_KG = 70
const val MIN_WEIGHT_KG = 30
const val MAX_WEIGHT_KG = 200

class HealthViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = Room.databaseBuilder(app, AppDatabase::class.java, "health.db").build().dayDao()

    private val prefs = app.getSharedPreferences("health", Application.MODE_PRIVATE)
    private val _weightKg = MutableStateFlow(prefs.getInt("weightKg", DEFAULT_WEIGHT_KG))
    val weightKg = _weightKg.asStateFlow()

    private val _onboarded = MutableStateFlow(prefs.getBoolean("onboarded", false))
    val onboarded = _onboarded.asStateFlow()

    fun finishOnboarding() {
        _onboarded.value = true
        prefs.edit().putBoolean("onboarded", true).apply()
    }

    fun changeWeight(delta: Int) {
        _weightKg.value = (_weightKg.value + delta).coerceIn(MIN_WEIGHT_KG, MAX_WEIGHT_KG)
        prefs.edit().putInt("weightKg", _weightKg.value).apply()
    }

    /** Последние семь записей, новые первыми. */
    val days = dao.lastWeek().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Запись за сегодня или пустая, если сегодня ещё ничего не вносили. */
    fun today(days: List<Day>): Day = days.firstOrNull { it.date == LocalDate.now().toString() } ?: Day(LocalDate.now().toString())

    private val lock = Mutex()

    /** Читает запись из базы и пишет обратно под замком: быстрые нажатия подряд не затирают друг друга. */
    fun change(update: (Day) -> Day) {
        viewModelScope.launch {
            lock.withLock {
                val date = LocalDate.now().toString()
                dao.save(update(dao.find(date) ?: Day(date)))
            }
        }
    }
}
