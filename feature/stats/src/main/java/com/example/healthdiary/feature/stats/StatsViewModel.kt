package com.example.healthdiary.feature.stats

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.DEFAULT_WEIGHT_KG
import com.example.healthdiary.core.data.Day
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.data.streak
import com.example.healthdiary.core.data.waterGoal
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Неделя в порядке времени, слева направо, плюс норма и серия. */
data class StatsState(val week: List<Day>, val goalMl: Int, val streak: Int)

class StatsViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = HealthRepository.get(app)

    val state = combine(repository.days, repository.weightKg) { days, weight ->
        val goal = waterGoal(weight)
        StatsState(days.reversed(), goal, streak(days, LocalDate.now(), goal))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, StatsState(emptyList(), waterGoal(DEFAULT_WEIGHT_KG), 0))
}
