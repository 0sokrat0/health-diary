package com.example.healthdiary.feature.journal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.Day
import com.example.healthdiary.core.data.HealthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Данные журнала: все дни и правка любого из них. */
class JournalViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = HealthRepository.get(app)

    /** Все записи, новые первыми. */
    val history = repository.history.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Запись за дату: сохранённая или пустая, чтобы можно было добавить забытый день. */
    suspend fun dayFor(date: String): Day = history.value.firstOrNull { it.date == date } ?: Day(date)

    fun save(day: Day) {
        viewModelScope.launch { repository.saveDay(day) }
    }
}
