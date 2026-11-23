package com.example.healthdiary.controller.stats

import android.app.Application
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.healthdiary.app.application
import com.example.healthdiary.app.graph
import com.example.healthdiary.usecase.CoachUseCase
import com.example.healthdiary.usecase.DiaryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

class StatsViewModel(
    private val app: Application,
    private val diary: DiaryUseCase,
    private val coach: CoachUseCase,
) : ViewModel() {
    val week = diary.observeWeek().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val insight = flow {
        emit(coach.weekInsight())
    }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val correlations = flow {
        emit(coach.correlationInsight())
    }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    suspend fun report(): Uri =
        withContext(Dispatchers.IO) {
            FileProvider.getUriForFile(app, "${app.packageName}.files", diary.createReport())
        }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val graph = graph()
                StatsViewModel(application(), graph.diary, graph.coach)
            }
        }
    }
}
