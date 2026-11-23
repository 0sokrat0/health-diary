package com.example.healthdiary.feature.journal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.repository.AppGraph
import com.example.healthdiary.core.domain.model.Day
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JournalViewModel(app: Application) : AndroidViewModel(app) {
    private val graph = AppGraph.get(app)

    val history =
        graph.observeHistory().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    suspend fun dayFor(date: String): Day =
        history.value.firstOrNull { it.date == date } ?: Day(date)

    fun save(day: Day) {
        viewModelScope.launch { graph.saveDay(day) }
    }
}
