package healthdiary.domain

import healthdiary.data.HealthRepository
import kotlinx.coroutines.flow.StateFlow

class ProfileUseCase(private val repo: HealthRepository) {
    val heightCm: StateFlow<Int> = repo.heightCm

    val onboarded: StateFlow<Boolean> = repo.onboarded

    fun saveHeight(cm: Int) = repo.saveHeight(cm)

    fun finishOnboarding() = repo.finishOnboarding()

    fun shouldAskHealthConnect(): Boolean = repo.shouldAskHealthConnect()

    fun markHealthConnectAsked() = repo.markHealthConnectAsked()
}
