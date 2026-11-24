package healthdiary.domain.usecase

import healthdiary.data.ProfileRepository

class AskHealthConnectOnceUseCase(private val profile: ProfileRepository) {
    /** True, если запрос доступа к Health Connect надо показать сейчас; повторно не покажем. */
    suspend operator fun invoke(): Boolean {
        if (!profile.shouldAskHealthConnect()) return false
        profile.markHealthConnectAsked()
        return true
    }
}
