package com.example.healthdiary.feature.stats

import android.app.Application
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.repository.AppGraph
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

class StatsViewModel(private val app: Application) : AndroidViewModel(app) {
    private val graph = AppGraph.get(app)

    val week = graph.observeWeek().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val insight = graph.observeInsight(viewModelScope, "week") { graph.getWeekInsight() }

    val correlations =
        graph.observeInsight(viewModelScope, "correlations") { graph.getCorrelationInsight() }

    suspend fun report(): Uri =
        withContext(Dispatchers.IO) {
            FileProvider.getUriForFile(app, "${app.packageName}.files", graph.createReport())
        }
}
