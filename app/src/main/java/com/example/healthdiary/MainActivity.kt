package com.example.healthdiary

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.ui.DropAnimation
import com.example.healthdiary.core.ui.HealthTheme
import com.example.healthdiary.core.ui.MoodFace
import com.example.healthdiary.core.ui.ProgressRing
import com.example.healthdiary.feature.profile.ProfileScreen
import com.example.healthdiary.feature.stats.StatsScreen
import com.example.healthdiary.feature.today.TodayScreen
import kotlinx.coroutines.launch

/** Состояние самого приложения: показано ли приветствие. */
class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = HealthRepository.get(app)
    val onboarded = repository.onboarded
    fun finishOnboarding() = repository.finishOnboarding()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HealthTheme {
                val model: AppViewModel = viewModel()
                val onboarded by model.onboarded.collectAsState()
                Surface(Modifier.fillMaxSize()) {
                    Crossfade(onboarded, label = "onboarding") { done -> if (done) HealthApp() else Onboarding(model::finishOnboarding) }
                }
            }
        }
    }
}

private enum class Tab(val title: String, val icon: ImageVector) {
    Today("Сегодня", Icons.Filled.Home),
    Stats("Статистика", Icons.AutoMirrored.Filled.List),
    Profile("Профиль", Icons.Filled.Person),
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
                Tab.Stats -> StatsScreen()
                Tab.Profile -> ProfileScreen()
            }
        }
    }
}

private const val ONBOARDING_PAGES = 3

/** Приветствие из трёх страниц: вода, сон, самочувствие. */
@Composable
fun Onboarding(onStart: () -> Unit) {
    val pager = rememberPagerState { ONBOARDING_PAGES }
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == ONBOARDING_PAGES - 1
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(pager, Modifier.weight(1f)) { page ->
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                when (page) {
                    0 -> DropAnimation(Modifier.size(200.dp))
                    1 -> ProgressRing(0.8f, MaterialTheme.colorScheme.tertiary, Modifier.size(160.dp)) { Text("7,5 ч", style = MaterialTheme.typography.headlineMedium) }
                    else -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { (1..5).forEach { MoodFace(it, selected = it == 4) } }
                }
                Text(
                    listOf("Пейте воду", "Высыпайтесь", "Следите за самочувствием")[page],
                    Modifier.padding(top = 24.dp),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    listOf(
                        "Одно касание добавляет стакан, кольцо показывает, сколько осталось до вашей нормы.",
                        "Отмечайте сон ползунком, приложение оценит его и подскажет, когда лечь пораньше.",
                        "Оценка от 1 до 5 за пару секунд, а на вкладке «Статистика» видно, как день связан со сном и водой.",
                    )[page],
                    Modifier.padding(top = 12.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(ONBOARDING_PAGES) { index ->
                val color = if (index == pager.currentPage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                Column(Modifier.size(10.dp).background(color, CircleShape)) {}
            }
        }
        Button(onClick = { if (last) onStart() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }) { Text(if (last) "Начать" else "Дальше") }
        TextButton(onClick = onStart, enabled = !last) { Text(if (last) " " else "Пропустить") }
    }
}
