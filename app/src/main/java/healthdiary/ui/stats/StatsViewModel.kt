package healthdiary.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.container
import healthdiary.domain.WeekSummary
import healthdiary.domain.usecase.CreateReportUseCase
import healthdiary.domain.usecase.GetCorrelationInsightUseCase
import healthdiary.domain.usecase.GetWeekInsightUseCase
import healthdiary.domain.usecase.ObserveWeekSummaryUseCase
import healthdiary.ui.common.InsightState
import healthdiary.ui.common.loadInsight
import healthdiary.ui.common.stateInScreen
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class StatsUiState(
    val week: WeekSummary = WeekSummary(emptyList(), emptyMap(), ""),
    val weekInsight: InsightState = InsightState.Loading,
    val correlations: InsightState = InsightState.Loading,
)

class StatsViewModel(
    observeWeek: ObserveWeekSummaryUseCase,
    getWeekInsight: GetWeekInsightUseCase,
    getCorrelations: GetCorrelationInsightUseCase,
    private val createReport: CreateReportUseCase,
) : ViewModel() {
    private val weekInsight = MutableStateFlow<InsightState>(InsightState.Loading)
    private val correlations = MutableStateFlow<InsightState>(InsightState.Loading)

    val state =
        combine(observeWeek(), weekInsight, correlations, ::StatsUiState)
            .stateInScreen(viewModelScope, StatsUiState())

    init {
        viewModelScope.launch { weekInsight.value = loadInsight { getWeekInsight() } }
        viewModelScope.launch { correlations.value = loadInsight { getCorrelations() } }
    }

    suspend fun report(): File = createReport()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = container()
                StatsViewModel(
                    ObserveWeekSummaryUseCase(container.diary),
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
