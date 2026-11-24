package healthdiary.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.container
import healthdiary.data.model.ThemeMode
import healthdiary.domain.usecase.AskHealthConnectOnceUseCase
import healthdiary.domain.usecase.CollectHealthUseCase
import healthdiary.domain.usecase.FinishOnboardingUseCase
import healthdiary.domain.usecase.GetHealthPermissionsUseCase
import healthdiary.domain.usecase.ObserveOnboardedUseCase
import healthdiary.domain.usecase.ObserveThemeModeUseCase
import healthdiary.domain.usecase.SetThemeModeUseCase
import kotlinx.coroutines.launch

class MainViewModel(
    observeOnboarded: ObserveOnboardedUseCase,
    observeThemeMode: ObserveThemeModeUseCase,
    private val setThemeModeUseCase: SetThemeModeUseCase,
    getHealthPermissions: GetHealthPermissionsUseCase,
    private val finishOnboardingUseCase: FinishOnboardingUseCase,
    private val collectHealth: CollectHealthUseCase,
    private val askHealthConnectOnce: AskHealthConnectOnceUseCase,
) : ViewModel() {
    val onboarded = observeOnboarded()
    val themeMode = observeThemeMode()
    val healthPermissions = getHealthPermissions()

    fun finishOnboarding() = finishOnboardingUseCase()

    fun setThemeMode(mode: ThemeMode) = setThemeModeUseCase(mode)

    fun syncHealth() {
        viewModelScope.launch { collectHealth() }
    }

    fun syncHealthAndAsk(askHealthConnect: () -> Unit) {
        viewModelScope.launch {
            collectHealth()
            if (askHealthConnectOnce()) askHealthConnect()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = container()
                MainViewModel(
                    ObserveOnboardedUseCase(container.profile),
                    ObserveThemeModeUseCase(container.profile),
                    SetThemeModeUseCase(container.profile),
                    GetHealthPermissionsUseCase(container.profile),
                    FinishOnboardingUseCase(container.profile),
                    CollectHealthUseCase(container.diary),
                    AskHealthConnectOnceUseCase(container.profile),
                )
            }
        }
    }
}
