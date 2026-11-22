package com.example.healthdiary.feature.stats

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.AiAssistant
import com.example.healthdiary.core.data.HealthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class StatsViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = HealthRepository.get(app)

    /** Неделя в порядке времени, слева направо. */
    val week = repository.days.map { it.reversed() }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val ai = AiAssistant(viewModelScope, repository, "week") { repository.weekInsight() }
}
