package healthdiary.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.graph
import healthdiary.domain.CoachUseCase
import healthdiary.domain.DiaryUseCase
import healthdiary.ui.common.stateInScreen
import java.io.File
import kotlinx.coroutines.flow.flow

class StatsViewModel(
    private val diary: DiaryUseCase,
    private val coach: CoachUseCase,
) : ViewModel() {
    val week = diary.observeWeek().stateInScreen(viewModelScope, emptyList())

    val insight = flow {
        emit(coach.weekInsight())
    }
        .stateInScreen(viewModelScope, null)

    val correlations = flow {
        emit(coach.correlationInsight())
    }
        .stateInScreen(viewModelScope, null)

    suspend fun report(): File = diary.createReport()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val graph = graph()
                StatsViewModel(graph.diary, graph.coach)
            }
        }
    }
}
