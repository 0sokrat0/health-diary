package healthdiary.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.container
import healthdiary.data.model.Day
import healthdiary.domain.usecase.CreateReportUseCase
import healthdiary.domain.usecase.GetCorrelationInsightUseCase
import healthdiary.domain.usecase.GetWeekInsightUseCase
import healthdiary.domain.usecase.ObserveWeekUseCase
import healthdiary.ui.common.InsightState
import healthdiary.ui.common.insightFlow
import healthdiary.ui.common.stateInScreen
import java.io.File
import kotlinx.coroutines.flow.combine

data class StatsUiState(
    val week: List<Day> = emptyList(),
    val weekInsight: InsightState = InsightState.Loading,
    val correlations: InsightState = InsightState.Loading,
)

class StatsViewModel(
    observeWeek: ObserveWeekUseCase,
    getWeekInsight: GetWeekInsightUseCase,
    getCorrelations: GetCorrelationInsightUseCase,
    private val createReport: CreateReportUseCase,
) : ViewModel() {
    val state =
        combine(
                observeWeek(),
                insightFlow { getWeekInsight() },
                insightFlow { getCorrelations() },
                ::StatsUiState,
            )
            .stateInScreen(viewModelScope, StatsUiState())

    suspend fun report(): File = createReport()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = container()
                StatsViewModel(
                    ObserveWeekUseCase(container.diary),
                    GetWeekInsightUseCase(container.diary, container.insights, container.ai),
                    GetCorrelationInsightUseCase(container.diary, container.insights, container.ai),
                    CreateReportUseCase(
                        container.diary,
                        container.medicines,
                        container.profile,
                        container.reports,
                    ),
                )
            }
        }
    }
}
