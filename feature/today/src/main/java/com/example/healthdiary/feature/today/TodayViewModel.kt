package com.example.healthdiary.feature.today

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.DEFAULT_WEIGHT_KG
import com.example.healthdiary.core.data.Day
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.data.streak
import com.example.healthdiary.core.data.todayOrEmpty
import com.example.healthdiary.core.data.waterGoal
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodayState(val day: Day, val goalMl: Int, val streak: Int)

class TodayViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = HealthRepository.get(app)

    val state = combine(repository.days, repository.weightKg) { days, weight ->
        val goal = waterGoal(weight)
        TodayState(days.todayOrEmpty(), goal, streak(days, LocalDate.now(), goal))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, TodayState(Day(LocalDate.now().toString()), waterGoal(DEFAULT_WEIGHT_KG), 0))

    fun addWater(ml: Int) = change { it.copy(waterMl = it.waterMl + ml) }
    fun resetWater() = change { it.copy(waterMl = 0) }
    fun setSleep(hours: Float) = change { it.copy(sleepHours = hours) }
    fun setMood(level: Int) = change { it.copy(mood = level) }

    private fun change(update: (Day) -> Day) {
        viewModelScope.launch { repository.changeToday(update) }
    }
}
