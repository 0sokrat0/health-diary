package healthdiary.ui.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.container
import healthdiary.data.DiaryRepository
import healthdiary.data.model.Day
import healthdiary.domain.usecase.SaveDayUseCase
import healthdiary.ui.common.stateInScreen
import kotlinx.coroutines.launch

class JournalViewModel(
    diary: DiaryRepository,
    private val saveDay: SaveDayUseCase,
) : ViewModel() {
    val history = diary.history.stateInScreen(viewModelScope, emptyList())

    fun save(original: Day, edited: Day) {
        viewModelScope.launch { saveDay(original, edited) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = container()
                JournalViewModel(
                    container.diary,
                    SaveDayUseCase(container.diary),
                )
            }
        }
    }
}
