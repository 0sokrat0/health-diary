package healthdiary

import android.Manifest
import android.annotation.SuppressLint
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import healthdiary.ui.HealthApp
import healthdiary.ui.MainViewModel
import healthdiary.ui.Onboarding
import healthdiary.ui.common.HealthTheme

@SuppressLint("InlinedApi")
private val RUNTIME_PERMISSIONS =
    arrayOf(Manifest.permission.POST_NOTIFICATIONS, Manifest.permission.ACTIVITY_RECOGNITION)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val model: MainViewModel = viewModel(factory = MainViewModel.Factory)
            val themeMode by model.themeMode.collectAsStateWithLifecycle()
            HealthTheme(themeMode) { Root(model) }
        }
    }

    @Composable
    private fun Root(model: MainViewModel) {
        val onboarded by model.onboarded.collectAsStateWithLifecycle()
        val themeMode by model.themeMode.collectAsStateWithLifecycle()
        val healthConnect =
            rememberLauncherForActivityResult(
                PermissionController.createRequestPermissionResultContract()
            ) {
                model.syncHealth()
            }
        val permissions =
            rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) {
                model.syncHealthAndAsk { healthConnect.launch(model.healthPermissions) }
            }
        LaunchedEffect(onboarded) { if (onboarded) permissions.launch(RUNTIME_PERMISSIONS) }
        Surface(Modifier.fillMaxSize()) {
            Crossfade(onboarded, label = "onboarding") { done ->
                if (done) HealthApp(themeMode, model::setThemeMode)
                else Onboarding(model::finishOnboarding)
            }
        }
    }
}
