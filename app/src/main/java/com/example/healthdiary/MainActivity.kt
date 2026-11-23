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
import com.example.healthdiary.core.data.HealthConnectSync
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.notifications.NotificationScheduler
import com.example.healthdiary.core.ui.HealthTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationScheduler.scheduleAll(this)
        lifecycleScope.launch {
            HealthRepository.get(application).allMedicines().forEach {
                NotificationScheduler.scheduleMedicine(this@MainActivity, it)
            }
        }
        setContent {
            HealthTheme {
                val repository = remember { HealthRepository.get(application) }
                val onboarded by repository.onboarded.collectAsState()
                val healthConnect =
                    rememberLauncherForActivityResult(HealthConnectSync.permissionContract()) {
                        lifecycleScope.launch { repository.collectHealth(applicationContext) }
                    }
                val permissions =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestMultiplePermissions()
                    ) {
                        lifecycleScope.launch {
                            repository.collectHealth(applicationContext)
                            if (
                                repository.shouldAskHealthConnect() &&
                                    HealthConnectSync.isAvailable(applicationContext) &&
                                    !HealthConnectSync.hasPermissions(applicationContext)
                            ) {
                                repository.markHealthConnectAsked()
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
                        if (done) HealthApp() else Onboarding(repository::finishOnboarding)
                    }
                }
            }
        }
    }
}
