package com.example.healthdiary.feature.today

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.Day
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.data.bmi
import com.example.healthdiary.core.data.challengeFor
import com.example.healthdiary.core.data.dayStreak
import com.example.healthdiary.core.data.healthScore
import com.example.healthdiary.core.data.insight
import com.example.healthdiary.core.data.todayDate
import com.example.healthdiary.core.data.todayOrEmpty
import com.example.healthdiary.core.data.todayPrompt
import com.example.healthdiary.core.data.withSymptomToggled
import com.example.healthdiary.core.data.yesterdayDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodayViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = HealthRepository.get(app)
    private val _lastWaterMl = MutableStateFlow(0)

    val today =
        repository.days
            .map { it.todayOrEmpty() }
            .stateIn(viewModelScope, SharingStarted.Eagerly, Day(todayDate()))

    val challenge =
        today
            .map { challengeFor(it) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, challengeFor(Day(todayDate())))

    val streak =
        repository.history.map { dayStreak(it) }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val scoreDelta =
        repository.days
            .map { days ->
                days
                    .firstOrNull { it.date == yesterdayDate() }
                    ?.let { healthScore(days.todayOrEmpty()) - healthScore(it) }
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val lastWeightKg =
        repository.history
            .map { days -> days.firstOrNull { it.weightKg > 0f }?.weightKg ?: 0f }
            .stateIn(viewModelScope, SharingStarted.Eagerly, 0f)

    val heightCm = repository.heightCm

    val lastWaterMl = _lastWaterMl.asStateFlow()

    val insight =
        repository.insight(viewModelScope, "today") {
            val day = repository.today()
            val weight = if (day.weightKg > 0f) day.weightKg else lastWeightKg.value
            repository.ask(todayPrompt(day, bmi(weight, heightCm.value)))
        }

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

    fun setWeight(kg: Float) = change { it.copy(weightKg = kg) }

    fun setNote(text: String) = change { it.copy(note = text) }

    fun saveHeight(cm: Int) = repository.saveHeight(cm)

    fun toggleSymptom(tag: String) = change { it.withSymptomToggled(tag) }

    private fun change(update: (Day) -> Day) {
        viewModelScope.launch { repository.changeToday(update) }
    }
}
