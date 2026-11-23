package com.example.healthdiary.controller.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.healthdiary.app.graph
import com.example.healthdiary.entity.Day
import com.example.healthdiary.usecase.DiaryUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JournalViewModel(private val diary: DiaryUseCase) : ViewModel() {
    val history =
        diary.observeHistory().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    suspend fun dayFor(date: String): Day =
        history.value.firstOrNull { it.date == date } ?: Day(date)

    fun save(day: Day) {
        viewModelScope.launch { diary.save(day) }
    }

    companion object {
        val Factory = viewModelFactory { initializer { JournalViewModel(graph().diary) } }
    }
}
