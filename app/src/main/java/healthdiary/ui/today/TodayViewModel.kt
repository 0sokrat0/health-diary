package healthdiary.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.container
import healthdiary.data.model.Day
import healthdiary.data.todayDate
import healthdiary.domain.DayProgress
import healthdiary.domain.challengeFor
import healthdiary.domain.usecase.ChangeTodayUseCase
import healthdiary.domain.usecase.GetTodayInsightUseCase
import healthdiary.domain.usecase.ObserveDayProgressUseCase
import healthdiary.domain.usecase.ObserveHeightUseCase
import healthdiary.domain.usecase.ObserveTodayUseCase
import healthdiary.domain.usecase.SaveHeightUseCase
import healthdiary.domain.withSymptomToggled
import healthdiary.ui.common.InsightState
import healthdiary.ui.common.insightFlow
import healthdiary.ui.common.stateInScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class TodayUiState(
    val day: Day = Day(todayDate()),
    val progress: DayProgress = DayProgress(challengeFor(Day(todayDate())), 0, null, 0f),
    val heightCm: Int = 0,
    val lastWaterMl: Int = 0,
    val insight: InsightState = InsightState.Loading,
)

class TodayViewModel(
    observeToday: ObserveTodayUseCase,
    observeProgress: ObserveDayProgressUseCase,
    observeHeight: ObserveHeightUseCase,
    getInsight: GetTodayInsightUseCase,
    private val changeToday: ChangeTodayUseCase,
    private val saveHeightUseCase: SaveHeightUseCase,
) : ViewModel() {
    private val lastWaterMl = MutableStateFlow(0)

    val state =
        combine(
                observeToday(),
                observeProgress(),
                observeHeight(),
                lastWaterMl,
                insightFlow { getInsight() },
                ::TodayUiState,
            )
            .stateInScreen(viewModelScope, TodayUiState())

    fun addWater(ml: Int) {
        lastWaterMl.value = ml
        change { it.copy(waterMl = it.waterMl + ml) }
    }

    fun undoWater() {
        val ml = lastWaterMl.value
        lastWaterMl.value = 0
        change { it.copy(waterMl = (it.waterMl - ml).coerceAtLeast(0)) }
    }

    fun setSleep(hours: Float) = change { it.copy(sleepHours = hours) }

    fun setMood(level: Int) = change { it.copy(mood = level) }

    fun addCoffee(delta: Int) = change { it.copy(coffee = (it.coffee + delta).coerceAtLeast(0)) }

    fun setWeight(kg: Float) = change { it.copy(weightKg = kg) }

    fun setNote(text: String) = change { it.copy(note = text) }

    fun saveHeight(cm: Int) = saveHeightUseCase(cm)

    fun toggleSymptom(tag: String) = change { it.withSymptomToggled(tag) }

    private fun change(update: (Day) -> Day) {
        viewModelScope.launch { changeToday(update) }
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
                    ChangeTodayUseCase(container.diary),
                    SaveHeightUseCase(container.profile),
                )
            }
        }
    }
}
