package healthdiary.controller.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.graph
import healthdiary.entity.Day
import healthdiary.entity.todayDate
import healthdiary.entity.withSymptomToggled
import healthdiary.usecase.CoachUseCase
import healthdiary.usecase.DiaryUseCase
import healthdiary.usecase.ProfileUseCase
import healthdiary.usecase.challengeFor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodayViewModel(
    private val diary: DiaryUseCase,
    private val profile: ProfileUseCase,
    private val coach: CoachUseCase,
) : ViewModel() {
    private val _lastWaterMl = MutableStateFlow(0)

    val today =
        diary.observeToday().stateIn(viewModelScope, SharingStarted.Eagerly, Day(todayDate()))

    val challenge =
        diary
            .observeChallenge()
            .stateIn(viewModelScope, SharingStarted.Eagerly, challengeFor(Day(todayDate())))

    val streak = diary.observeStreak().stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val scoreDelta = diary.observeScoreDelta().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val lastWeightKg = diary.observeLastWeight().stateIn(viewModelScope, SharingStarted.Eagerly, 0f)

    val heightCm = profile.heightCm

    val lastWaterMl = _lastWaterMl.asStateFlow()

    val insight = flow {
        emit(coach.todayInsight())
    }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun addWater(ml: Int) {
        _lastWaterMl.value = ml
        change { it.copy(waterMl = it.waterMl + ml) }
    }

    fun undoWater() {
        val ml = _lastWaterMl.value
        _lastWaterMl.value = 0
        change { it.copy(waterMl = (it.waterMl - ml).coerceAtLeast(0)) }
    }

    fun setSleep(hours: Float) = change { it.copy(sleepHours = hours) }

    fun setMood(level: Int) = change { it.copy(mood = level) }

    fun addCoffee(delta: Int) = change { it.copy(coffee = (it.coffee + delta).coerceAtLeast(0)) }

    fun setWeight(kg: Float) = change { it.copy(weightKg = kg) }

    fun setNote(text: String) = change { it.copy(note = text) }

    fun saveHeight(cm: Int) = profile.saveHeight(cm)

    fun toggleSymptom(tag: String) = change { it.withSymptomToggled(tag) }

    private fun change(update: (Day) -> Day) {
        viewModelScope.launch { diary.changeToday(update) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val graph = graph()
                TodayViewModel(graph.diary, graph.profile, graph.coach)
            }
        }
    }
}
