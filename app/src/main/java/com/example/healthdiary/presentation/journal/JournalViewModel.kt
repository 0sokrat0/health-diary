package com.example.healthdiary.presentation.journal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.AppGraph
import com.example.healthdiary.domain.model.Day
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
