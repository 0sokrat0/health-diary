package com.example.healthdiary.feature.today

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.Day
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.data.bmi
import com.example.healthdiary.core.data.healthScore
import com.example.healthdiary.core.data.insight
import com.example.healthdiary.core.data.todayPrompt
import com.example.healthdiary.core.data.todayOrEmpty
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


/** Данные экрана «Сегодня»: запись дня, индекс, вес и расшифровка ИИ. */
class TodayViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = HealthRepository.get(app)
    private val _lastWaterMl = MutableStateFlow(0)

    /** Запись за сегодня; пока база не ответила, пустая. */
    val today = repository.days.map { it.todayOrEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Day(LocalDate.now().toString()))

    /** На сколько пунктов индекс дня выше вчерашнего; null, если вчера записей не было. */
    val scoreDelta = repository.days.map { days ->
        days.firstOrNull { it.date == LocalDate.now().minusDays(1).toString() }?.let { healthScore(days.todayOrEmpty()) - healthScore(it) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Последний отмеченный вес; 0, если вес ещё ни разу не вводили. */
    val lastWeightKg = repository.history.map { days -> days.firstOrNull { it.weightKg > 0f }?.weightKg ?: 0f }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0f)

    val heightCm = repository.heightCm

    /** Сколько воды добавлено последним нажатием: его можно отменить. */
    val lastWaterMl = _lastWaterMl.asStateFlow()

    /** Расшифровка дня от нейросети; null, пока ответа нет или если его не будет. */
    val insight = repository.insight(viewModelScope, "today") { val day = repository.today()
        val weight = if (day.weightKg > 0f) day.weightKg else lastWeightKg.value
        repository.ask(todayPrompt(day, bmi(weight, heightCm.value))) }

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

    fun toggleSymptom(tag: String) = change { day ->
        val tags = day.symptoms.split(',').filter { it.isNotBlank() }
        day.copy(symptoms = (if (tag in tags) tags - tag else tags + tag).joinToString(","))
    }

    private fun change(update: (Day) -> Day) {
        viewModelScope.launch { repository.changeToday(update) }
    }
}
