package healthdiary.ui.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.container
import healthdiary.data.model.Day
import healthdiary.domain.usecase.ObserveHistoryUseCase
import healthdiary.domain.usecase.SaveDayUseCase
import healthdiary.ui.common.stateInScreen
import kotlinx.coroutines.launch

class JournalViewModel(
    observeHistory: ObserveHistoryUseCase,
    private val saveDay: SaveDayUseCase,
) : ViewModel() {
    val history = observeHistory().stateInScreen(viewModelScope, emptyList())

    fun save(original: Day, edited: Day) {
        viewModelScope.launch { saveDay(original, edited) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = container()
                JournalViewModel(
                    ObserveHistoryUseCase(container.diary),
                    SaveDayUseCase(container.diary),
                )
            }
        }
    }
}
