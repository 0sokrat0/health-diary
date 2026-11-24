package healthdiary.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.container
import healthdiary.data.DiaryRepository
import healthdiary.data.ProfileRepository
import healthdiary.data.model.ThemeMode
import healthdiary.domain.usecase.AskHealthConnectOnceUseCase
import kotlinx.coroutines.launch

class MainViewModel(
    private val profile: ProfileRepository,
    private val diary: DiaryRepository,
    private val askHealthConnectOnce: AskHealthConnectOnceUseCase,
) : ViewModel() {
    val onboarded = profile.onboarded
    val themeMode = profile.themeMode
    val healthPermissions = profile.healthPermissions

    fun finishOnboarding() = profile.finishOnboarding()

    fun setThemeMode(mode: ThemeMode) = profile.setThemeMode(mode)

    fun syncHealth() {
        viewModelScope.launch { diary.collectHealth() }
    }

    fun syncHealthAndAsk(askHealthConnect: () -> Unit) {
        viewModelScope.launch {
            diary.collectHealth()
            if (askHealthConnectOnce()) askHealthConnect()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = container()
                MainViewModel(
                    container.profile,
                    container.diary,
                    AskHealthConnectOnceUseCase(container.profile),
                )
            }
        }
    }
}
