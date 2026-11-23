package com.example.healthdiary.feature.stats

import android.app.Application
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.data.ReportPdf
import com.example.healthdiary.core.data.correlationPrompt
import com.example.healthdiary.core.data.insight
import com.example.healthdiary.core.data.weekPrompt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

private const val REPORT_DAYS = 30
private const val CORRELATION_DAYS = 30
private const val MIN_CORRELATION_DAYS = 3

class StatsViewModel(private val app: Application) : AndroidViewModel(app) {
    private val repository = HealthRepository.get(app)

    val week =
        repository.days
            .map { it.reversed() }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val insight =
        repository.insight(viewModelScope, "week") {
            val days = repository.week()
            check(days.isNotEmpty()) { "Нет записей для разбора" }
            repository.ask(weekPrompt(days))
        }

    val correlations =
        repository.insight(viewModelScope, "correlations") {
            val days = repository.lastDays(CORRELATION_DAYS)
            check(days.size >= MIN_CORRELATION_DAYS) { "Мало записей для поиска связей" }
            repository.ask(correlationPrompt(days))
        }

    suspend fun report(): Uri =
        withContext(Dispatchers.IO) {
            val file =
                ReportPdf.create(
                    app,
                    repository.lastDays(REPORT_DAYS),
                    repository.allMedicines(),
                    repository.intakes(REPORT_DAYS),
                    repository.heightCm.value,
                )
            FileProvider.getUriForFile(app, "${app.packageName}.files", file)
        }
}
