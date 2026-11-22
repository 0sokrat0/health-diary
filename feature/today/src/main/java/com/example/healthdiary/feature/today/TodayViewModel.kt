package com.example.healthdiary.feature.today

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.Day
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.data.todayOrEmpty
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodayViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = HealthRepository.get(app)

    /** Запись за сегодня; пока база не ответила, пустая. */
    val today = repository.days.map { it.todayOrEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Day(LocalDate.now().toString()))

    fun addWater(ml: Int) = change { it.copy(waterMl = it.waterMl + ml) }
    fun resetWater() = change { it.copy(waterMl = 0) }
    fun setSleep(hours: Float) = change { it.copy(sleepHours = hours) }
    fun setMood(level: Int) = change { it.copy(mood = level) }

    private fun change(update: (Day) -> Day) {
        viewModelScope.launch { repository.changeToday(update) }
    }
}
