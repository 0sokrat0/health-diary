package healthdiary.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.container
import healthdiary.data.model.Day
import healthdiary.data.todayDate
import healthdiary.domain.DayProgress
import healthdiary.domain.TodayEntry
import healthdiary.domain.challengeFor
import healthdiary.domain.usecase.GetTodayInsightUseCase
import healthdiary.domain.usecase.ObserveDayProgressUseCase
import healthdiary.domain.usecase.ObserveHeightUseCase
import healthdiary.domain.usecase.ObserveTodayUseCase
import healthdiary.domain.usecase.RecordTodayEntryUseCase
import healthdiary.domain.usecase.SaveHeightUseCase
import healthdiary.ui.common.InsightState
import healthdiary.ui.common.loadInsight
import healthdiary.ui.common.stateInScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class TodayUiState(
    val day: Day = Day(todayDate()),
    val progress: DayProgress =
        DayProgress(challengeFor(Day(todayDate())), 0, null, 0f, 0, emptyList()),
    val heightCm: Int = 0,
    val lastWaterMl: Int = 0,
    val insight: InsightState = InsightState.Loading,
)

class TodayViewModel(
    observeToday: ObserveTodayUseCase,
    observeProgress: ObserveDayProgressUseCase,
    observeHeight: ObserveHeightUseCase,
    getInsight: GetTodayInsightUseCase,
    private val recordEntry: RecordTodayEntryUseCase,
    private val saveHeightUseCase: SaveHeightUseCase,
) : ViewModel() {
    private val lastWaterMl = MutableStateFlow(0)
    private val insight = MutableStateFlow<InsightState>(InsightState.Loading)

    val state =
        combine(
                observeToday(),
                observeProgress(),
                observeHeight(),
                lastWaterMl,
                insight,
                ::TodayUiState,
            )
            .stateInScreen(viewModelScope, TodayUiState())

    init {
        viewModelScope.launch { insight.value = loadInsight { getInsight() } }
    }

    fun addWater(ml: Int) {
        lastWaterMl.value = ml
        record(TodayEntry.Water(ml))
    }

    fun undoWater() {
        val ml = lastWaterMl.value
        lastWaterMl.value = 0
        record(TodayEntry.UndoWater(ml))
    }

    fun setSleep(hours: Float) = record(TodayEntry.Sleep(hours))

    fun setMood(level: Int) = record(TodayEntry.Mood(level))

    fun addCoffee(delta: Int) = record(TodayEntry.Coffee(delta))

    fun setWeight(kg: Float) = record(TodayEntry.Weight(kg))

    fun setNote(text: String) = record(TodayEntry.Note(text))

    fun saveHeight(cm: Int) = saveHeightUseCase(cm)

    fun toggleSymptom(tag: String) = record(TodayEntry.Symptom(tag))

    private fun record(entry: TodayEntry) {
        viewModelScope.launch { recordEntry(entry) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = container()
                TodayViewModel(
                    ObserveTodayUseCase(container.diary),
                    ObserveDayProgressUseCase(container.diary),
                    ObserveHeightUseCase(container.profile),
                    GetTodayInsightUseCase(
                        container.diary,
                        container.profile,
                        container.insights,
                        container.ai,
                    ),
                    RecordTodayEntryUseCase(container.diary),
                    SaveHeightUseCase(container.profile),
                )
            }
        }
    }
}
