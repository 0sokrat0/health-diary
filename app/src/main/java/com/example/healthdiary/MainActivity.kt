package com.example.healthdiary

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.healthdiary.app.AppGraph
import com.example.healthdiary.controller.HealthApp
import com.example.healthdiary.controller.Onboarding
import com.example.healthdiary.controller.common.HealthTheme
import com.example.healthdiary.controller.notifications.NotificationScheduler
import com.example.healthdiary.repo.device.HealthConnectSync
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationScheduler.scheduleAll(this)
        lifecycleScope.launch {
            AppGraph.get(application).listMedicines().forEach {
                NotificationScheduler.scheduleMedicine(this@MainActivity, it)
            }
        }
        setContent {
            HealthTheme {
                val graph = remember { AppGraph.get(application) }
                val onboarded by graph.observeOnboarded().collectAsState()
                val healthConnect =
                    rememberLauncherForActivityResult(HealthConnectSync.permissionContract()) {
                        lifecycleScope.launch { graph.collectHealthData() }
                    }
                val permissions =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestMultiplePermissions()
                    ) {
                        lifecycleScope.launch {
                            graph.collectHealthData()
                            if (
                                graph.healthConnectPrompt.shouldAsk() &&
                                    HealthConnectSync.isAvailable(applicationContext) &&
                                    !HealthConnectSync.hasPermissions(applicationContext)
                            ) {
                                graph.healthConnectPrompt.markAsked()
                                healthConnect.launch(HealthConnectSync.permissions)
                            }
                        }
                    }
                LaunchedEffect(onboarded) {
                    if (!onboarded) return@LaunchedEffect
                    permissions.launch(
                        arrayOf(
                            Manifest.permission.POST_NOTIFICATIONS,
                            Manifest.permission.ACTIVITY_RECOGNITION,
                        )
                    )
                }
                Surface(Modifier.fillMaxSize()) {
                    Crossfade(onboarded, label = "onboarding") { done ->
                        if (done) HealthApp() else Onboarding(graph.finishOnboarding::invoke)
                    }
                }
            }
        }
    }
}
