package healthdiary

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import healthdiary.app.application
import healthdiary.app.graph
import healthdiary.controller.HealthApp
import healthdiary.controller.Onboarding
import healthdiary.controller.common.HealthTheme
import healthdiary.controller.notifications.NotificationScheduler
import healthdiary.repo.device.HealthConnectSync
import kotlinx.coroutines.launch

private val RUNTIME_PERMISSIONS =
    arrayOf(Manifest.permission.POST_NOTIFICATIONS, Manifest.permission.ACTIVITY_RECOGNITION)

class MainActivity : ComponentActivity() {
    private val graph by lazy { application.graph }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        scheduleReminders()
        setContent { HealthTheme { Root() } }
    }

    private fun scheduleReminders() {
        NotificationScheduler.scheduleAll(this)
        lifecycleScope.launch {
            graph.medicines.list().forEach {
                NotificationScheduler.scheduleMedicine(this@MainActivity, it)
            }
        }
    }

    @Composable
    private fun Root() {
        val onboarded by graph.profile.onboarded.collectAsState()
        val healthConnect =
            rememberLauncherForActivityResult(HealthConnectSync.permissionContract()) {
                lifecycleScope.launch { graph.diary.collectHealth() }
            }
        val permissions =
            rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) {
                lifecycleScope.launch {
                    graph.diary.collectHealth()
                    if (shouldAskHealthConnect()) {
                        graph.profile.markHealthConnectAsked()
                        healthConnect.launch(HealthConnectSync.permissions)
                    }
                }
            }
        LaunchedEffect(onboarded) { if (onboarded) permissions.launch(RUNTIME_PERMISSIONS) }
        Surface(Modifier.fillMaxSize()) {
            Crossfade(onboarded, label = "onboarding") { done ->
                if (done) HealthApp() else Onboarding(graph.profile::finishOnboarding)
            }
        }
    }

    private suspend fun shouldAskHealthConnect(): Boolean =
        graph.profile.shouldAskHealthConnect() &&
            HealthConnectSync.isAvailable(this) &&
            !HealthConnectSync.hasPermissions(this)
}
