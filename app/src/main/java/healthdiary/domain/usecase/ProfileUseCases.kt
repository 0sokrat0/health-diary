package healthdiary.domain.usecase

import healthdiary.data.ProfileRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveOnboardedUseCase(private val profile: ProfileRepository) {
    operator fun invoke(): StateFlow<Boolean> = profile.onboarded
}

class FinishOnboardingUseCase(private val profile: ProfileRepository) {
    operator fun invoke() = profile.finishOnboarding()
}

class ObserveHeightUseCase(private val profile: ProfileRepository) {
    operator fun invoke(): StateFlow<Int> = profile.heightCm
}

class SaveHeightUseCase(private val profile: ProfileRepository) {
    operator fun invoke(cm: Int) = profile.saveHeight(cm)
}

class GetHealthPermissionsUseCase(private val profile: ProfileRepository) {
    operator fun invoke(): Set<String> = profile.healthPermissions
}

class AskHealthConnectOnceUseCase(private val profile: ProfileRepository) {
    /** True, если запрос доступа к Health Connect надо показать сейчас; повторно не покажем. */
    suspend operator fun invoke(): Boolean {
        if (!profile.shouldAskHealthConnect()) return false
        profile.markHealthConnectAsked()
        return true
    }
}
