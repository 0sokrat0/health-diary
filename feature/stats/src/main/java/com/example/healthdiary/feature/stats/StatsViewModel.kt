package com.example.healthdiary.feature.stats

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.HealthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class StatsViewModel(app: Application) : AndroidViewModel(app) {
    /** Неделя в порядке времени, слева направо. */
    val week = HealthRepository.get(app).days.map { it.reversed() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
}
