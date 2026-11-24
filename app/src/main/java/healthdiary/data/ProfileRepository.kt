package healthdiary.data

import healthdiary.data.device.HealthConnectDataSource
import healthdiary.data.local.PreferencesDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProfileRepository(
    private val preferences: PreferencesDataSource,
    private val healthConnect: HealthConnectDataSource,
) {
    private val _heightCm = MutableStateFlow(preferences.heightCm)
    private val _onboarded = MutableStateFlow(preferences.onboarded)

    val heightCm: StateFlow<Int> = _heightCm.asStateFlow()

    val onboarded: StateFlow<Boolean> = _onboarded.asStateFlow()

    val healthPermissions: Set<String> = healthConnect.permissions

    fun saveHeight(cm: Int) {
        _heightCm.value = cm
        preferences.heightCm = cm
    }

    fun finishOnboarding() {
        _onboarded.value = true
        preferences.onboarded = true
    }

    suspend fun shouldAskHealthConnect(): Boolean =
        !preferences.healthConnectAsked &&
            healthConnect.isAvailable() &&
            !healthConnect.hasPermissions()

    fun markHealthConnectAsked() {
        preferences.healthConnectAsked = true
    }
}
