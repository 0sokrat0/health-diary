package com.example.healthdiary.feature.today

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.repository.AppGraph
import com.example.healthdiary.core.domain.model.Day
import com.example.healthdiary.core.domain.rules.challengeFor
import com.example.healthdiary.core.domain.rules.todayDate
import com.example.healthdiary.core.domain.rules.withSymptomToggled
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodayViewModel(app: Application) : AndroidViewModel(app) {
    private val graph = AppGraph.get(app)
    private val _lastWaterMl = MutableStateFlow(0)

    val today =
        graph.observeToday().stateIn(viewModelScope, SharingStarted.Eagerly, Day(todayDate()))

    val challenge =
        graph
            .observeChallenge()
            .stateIn(viewModelScope, SharingStarted.Eagerly, challengeFor(Day(todayDate())))

    val streak = graph.observeStreak().stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val scoreDelta = graph.observeScoreDelta().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val lastWeightKg = graph.observeLastWeight().stateIn(viewModelScope, SharingStarted.Eagerly, 0f)

    val heightCm = graph.observeHeight()

    val lastWaterMl = _lastWaterMl.asStateFlow()

    val insight = graph.observeInsight(viewModelScope, "today") { graph.getTodayInsight() }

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

    fun saveHeight(cm: Int) = graph.saveHeight(cm)

    fun toggleSymptom(tag: String) = change { it.withSymptomToggled(tag) }

    private fun change(update: (Day) -> Day) {
        viewModelScope.launch { graph.changeToday(update) }
    }
}
