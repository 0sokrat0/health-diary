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
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.healthdiary.app.application
import com.example.healthdiary.app.graph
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
            application.graph.medicines.list().forEach {
                NotificationScheduler.scheduleMedicine(this@MainActivity, it)
            }
        }
        setContent {
            HealthTheme {
                val graph = application.graph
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
                            if (
                                graph.profile.shouldAskHealthConnect() &&
                                    HealthConnectSync.isAvailable(applicationContext) &&
                                    !HealthConnectSync.hasPermissions(applicationContext)
                            ) {
                                graph.profile.markHealthConnectAsked()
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
                        if (done) HealthApp() else Onboarding(graph.profile::finishOnboarding)
                    }
                }
            }
        }
    }
}
