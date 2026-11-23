package com.example.healthdiary

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.healthdiary.core.data.HealthConnectSync
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.ui.LottieIcon
import com.example.healthdiary.core.ui.HealthTheme
import com.example.healthdiary.core.ui.MoodFace
import com.example.healthdiary.core.ui.R
import com.example.healthdiary.core.notifications.NotificationScheduler
import com.example.healthdiary.feature.journal.JournalScreen
import com.example.healthdiary.feature.medicines.MedicinesScreen
import com.example.healthdiary.feature.stats.StatsScreen
import com.example.healthdiary.feature.today.TodayScreen
import kotlinx.coroutines.launch

/** Единственная активность: приветствие, нижняя навигация и запрос разрешений. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationScheduler.scheduleAll(this)
        lifecycleScope.launch { HealthRepository.get(application).allMedicines().forEach { NotificationScheduler.scheduleMedicine(this@MainActivity, it) } }
        setContent {
            HealthTheme {
                val repository = remember { HealthRepository.get(application) }
                val onboarded by repository.onboarded.collectAsState()
                val healthConnect = rememberLauncherForActivityResult(HealthConnectSync.permissionContract()) {
                    lifecycleScope.launch { repository.collectHealth(applicationContext) }
                }
                val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
                    lifecycleScope.launch {
                        repository.collectHealth(applicationContext)
                        if (HealthConnectSync.isAvailable(applicationContext) && !HealthConnectSync.hasPermissions(applicationContext)) healthConnect.launch(HealthConnectSync.permissions)
                    }
                }
                LaunchedEffect(onboarded) {
                    if (!onboarded) return@LaunchedEffect
                    permissions.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS, Manifest.permission.ACTIVITY_RECOGNITION))
                }
                Surface(Modifier.fillMaxSize()) {
                    Crossfade(onboarded, label = "onboarding") { done -> if (done) HealthApp() else Onboarding(repository::finishOnboarding) }
                }
            }
        }
    }
}

private enum class Tab(val title: String, val icon: ImageVector) {
    Today("Сегодня", Icons.Filled.WaterDrop),
    Medicines("Лекарства", Icons.Filled.Medication),
    Journal("Журнал", Icons.Filled.History),
    Stats("Статистика", Icons.Filled.BarChart),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthApp() {
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    Scaffold(
        topBar = { TopAppBar(title = { Text(tab.title) }) },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach {
                    NavigationBarItem(selected = tab == it, onClick = { tab = it }, icon = { Icon(it.icon, contentDescription = null) }, label = { Text(it.title) })
                }
            }
        },
    ) { padding ->
        Crossfade(tab, Modifier.padding(padding), label = "tab") { current ->
            when (current) {
                Tab.Today -> TodayScreen()
                Tab.Medicines -> MedicinesScreen()
                Tab.Journal -> JournalScreen()
                Tab.Stats -> StatsScreen()
            }
        }
    }
}

private class OnboardingPage(val title: String, val text: String, val visual: @Composable () -> Unit)

private val ONBOARDING = listOf(
    OnboardingPage("Пейте воду", "Одно касание добавляет стакан, кольцо показывает, сколько осталось до вашей нормы.") {
        LottieIcon(R.raw.emoji_drop, Modifier.size(200.dp))
    },
    OnboardingPage("Высыпайтесь", "Отмечайте сон ползунком, приложение оценит его и подскажет, когда лечь пораньше.") {
        LottieIcon(R.raw.emoji_sleep, Modifier.size(200.dp))
    },
    OnboardingPage("Следите за самочувствием", "Оценка от 1 до 5 за пару секунд, а на вкладке «Статистика» видно, как день связан со сном и водой.") {
        MoodFace(5, selected = true, Modifier.size(200.dp))
    },
)

/** Приветствие из трёх страниц: вода, сон, самочувствие. */
@Composable
fun Onboarding(onStart: () -> Unit) {
    val pager = rememberPagerState { ONBOARDING.size }
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == ONBOARDING.lastIndex
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(pager, Modifier.weight(1f)) { index ->
            val page = ONBOARDING[index]
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                page.visual()
                Text(page.title, Modifier.padding(top = 24.dp), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                Text(page.text, Modifier.padding(top = 12.dp), textAlign = TextAlign.Center)
            }
        }
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ONBOARDING.indices.forEach { index ->
                val color = if (index == pager.currentPage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                Box(Modifier.size(10.dp).background(color, CircleShape))
            }
        }
        Button(onClick = { if (last) onStart() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }) { Text(if (last) "Начать" else "Дальше") }
        TextButton(onClick = onStart, enabled = !last) { Text(if (last) " " else "Пропустить") }
    }
}
