package healthdiary.ui.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.graph
import healthdiary.domain.Day
import healthdiary.domain.DiaryUseCase
import healthdiary.ui.common.stateInScreen
import kotlinx.coroutines.launch

class JournalViewModel(private val diary: DiaryUseCase) : ViewModel() {
    val history = diary.observeHistory().stateInScreen(viewModelScope, emptyList())

    suspend fun dayFor(date: String): Day =
        history.value.firstOrNull { it.date == date } ?: Day(date)

    fun save(day: Day) {
        viewModelScope.launch { diary.save(day) }
    }

    companion object {
        val Factory = viewModelFactory { initializer { JournalViewModel(graph().diary) } }
    }
}
