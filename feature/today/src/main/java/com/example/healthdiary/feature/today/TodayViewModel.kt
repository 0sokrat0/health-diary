package com.example.healthdiary.feature.today

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.AiAssistant
import com.example.healthdiary.core.data.Day
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.data.todayOrEmpty
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodayViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = HealthRepository.get(app)
    private val _lastWaterMl = MutableStateFlow(0)

    /** Запись за сегодня; пока база не ответила, пустая. */
    val today = repository.days.map { it.todayOrEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Day(LocalDate.now().toString()))

    /** Сколько воды добавлено последним нажатием: его можно отменить. */
    val lastWaterMl = _lastWaterMl.asStateFlow()

    val ai = AiAssistant(viewModelScope, repository, "today") { repository.todayAdvice() }

    fun addWater(ml: Int) {
        _lastWaterMl.value = ml
        change { it.copy(waterMl = it.waterMl + ml) }
    }

    fun undoWater() {
        val ml = _lastWaterMl.value
        _lastWaterMl.value = 0
        change { it.copy(waterMl = (it.waterMl - ml).coerceAtLeast(0)) }
    }

    fun setSleep(hours: Float) = change { it.copy(sleepHours = hours) }
    fun setMood(level: Int) = change { it.copy(mood = level) }
    fun addCoffee(delta: Int) = change { it.copy(coffee = (it.coffee + delta).coerceAtLeast(0)) }

    private fun change(update: (Day) -> Day) {
        viewModelScope.launch { repository.changeToday(update) }
    }
}
