package com.example.healthdiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import java.time.LocalDate

// Стандартная схема Material 3 с одним акцентом: вода, голубой с контрастом 5.9:1 к белому тексту кнопок
private val LightColors = lightColorScheme(primary = Color(0xFF0369A1), tertiary = Color(0xFF6D28D9))
private val DarkColors = darkColorScheme(primary = Color(0xFF7DD3FC), tertiary = Color(0xFFC4B5FD))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
                val model: HealthViewModel = viewModel()
                val onboarded by model.onboarded.collectAsState()
                Surface(Modifier.fillMaxSize()) {
                    Crossfade(onboarded, label = "onboarding") { done -> if (done) HealthScreen(model) else Onboarding(model::finishOnboarding) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthScreen(model: HealthViewModel) {
    val days by model.days.collectAsState()
    val weight by model.weightKg.collectAsState()
    val goal = waterGoal(weight)
    val today = model.today(days)
    val week = days.reversed() // в базе новые первыми, на графике слева направо по времени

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
            LazyColumn(
                Modifier.padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when (current) {
                    Tab.Today -> {
                        item {
                            AsyncImage(
                                model = R.drawable.banner,
                                contentDescription = null, // декоративная картинка
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(16.dp)),
                            )
                        }
                        item { TodayCard(today, goal, model) }
                        item { AdviceCard(today, goal) }
                    }
                    Tab.Stats -> {
                        item { StatsCard(week, streak(days, LocalDate.now(), goal)) }
                        item { BarChart("Вода за неделю, мл", week, MaterialTheme.colorScheme.primary, goal.toFloat()) { it.waterMl.toFloat() } }
                        item { BarChart("Сон за неделю, ч", week, MaterialTheme.colorScheme.tertiary, 12f) { it.sleepHours } }
                        item { BarChart("Самочувствие за неделю, 1–5", week, MaterialTheme.colorScheme.secondary, 5f) { it.mood.toFloat() } }
                    }
                    Tab.Profile -> item { ProfileCard(weight, goal, model) }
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

/** Карточка с заголовком: один вид для всех блоков экрана. */
@Composable
fun Section(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) = Card(
    modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        content()
    }
}

@Composable
fun ProfileCard(weight: Int, goal: Int, model: HealthViewModel) = Section("Вес и норма воды") {
    Text("Вес: $weight кг", style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { model.changeWeight(-1) }) { Text("−1 кг") }
        OutlinedButton(onClick = { model.changeWeight(1) }) { Text("+1 кг") }
    }
    Text("Норма воды: $goal мл в день, $ML_PER_KG мл на килограмм веса.")
}

@Composable
fun TodayCard(today: Day, goal: Int, model: HealthViewModel) = Section("Отметить сегодня") {
    Text("Вода: ${today.waterMl} из $goal мл", style = MaterialTheme.typography.titleSmall)
    val progress by animateFloatAsState((today.waterMl / goal.toFloat()).coerceAtMost(1f), label = "water progress")
    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { model.change { it.copy(waterMl = it.waterMl + 250) } }) { Text("+250 мл") }
        Button(onClick = { model.change { it.copy(waterMl = it.waterMl + 500) } }) { Text("+500 мл") }
        OutlinedButton(onClick = { model.change { it.copy(waterMl = 0) } }) { Text("Сбросить") }
    }

    Text("Сон: ${today.sleepHours} ч", style = MaterialTheme.typography.titleSmall)
    Slider(
        value = today.sleepHours,
        onValueChange = { hours -> model.change { it.copy(sleepHours = hours) } },
        valueRange = 0f..12f,
        steps = 23,
        modifier = Modifier.semantics { contentDescription = "Сон, часов" },
    )

    Text("Самочувствие, 1 плохо, 5 отлично", style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (1..5).forEach { mood ->
            FilterChip(selected = today.mood == mood, onClick = { model.change { it.copy(mood = mood) } }, label = { Text("$mood") })
        }
    }
}

@Composable
fun StatsCard(week: List<Day>, streak: Int) = Section("Итоги недели") {
    val water = week.map { it.waterMl }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
    val sleep = week.filter { it.sleepHours > 0 }.map { it.sleepHours }.average().takeIf { !it.isNaN() } ?: 0.0
    Text("Серия дней с выполненной нормой воды: $streak")
    Text("В среднем воды в день: $water мл")
    Text("В среднем сна: ${"%.1f".format(sleep)} ч")
}

@Composable
fun AdviceCard(today: Day, goal: Int) = Section("Рекомендации", Modifier.animateContentSize()) {
    adviceFor(today, goal).forEach { Text("• $it") }
}

/** Столбики по дням: над столбиком значение, под ним число месяца; пустая неделя объясняется текстом. */
@Composable
fun BarChart(title: String, week: List<Day>, color: Color, max: Float, value: (Day) -> Float) = Section(title) {
    if (week.isEmpty()) {
        DropAnimation(Modifier.size(96.dp).align(Alignment.CenterHorizontally))
        Text("Пока нет записей: внесите данные за сегодня.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        return@Section
    }
    val summary = week.joinToString("; ") { "${it.date.takeLast(2)} число: ${"%.1f".format(value(it))}" }
    Row(
        Modifier.fillMaxWidth().semantics { contentDescription = "$title. $summary" },
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom,
    ) {
        week.forEach { day ->
            val fraction by animateFloatAsState((value(day) / max).coerceIn(0.02f, 1f), label = "bar")
            Column(Modifier.width(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("%.0f".format(value(day)).takeIf { value(day) % 1f == 0f } ?: "%.1f".format(value(day)), style = MaterialTheme.typography.labelSmall)
                Box(
                    Modifier.width(28.dp).height(100.dp * fraction)
                        .background(color, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)),
                )
                Text(day.date.takeLast(2), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Капля воды: Lottie-анимация из res/raw. */
@Composable
fun DropAnimation(modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.water_drop))
    LottieAnimation(composition, modifier, iterations = LottieConstants.IterateForever)
}

/** Первый запуск: что умеет приложение и кнопка «Начать». */
@Composable
fun Onboarding(onStart: () -> Unit) = Column(
    Modifier.fillMaxSize().padding(32.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    DropAnimation(Modifier.size(200.dp))
    Text("Дневник воды и сна", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
    Text(
        "Отмечайте воду, сон и самочувствие, смотрите графики за неделю и получайте рекомендации.",
        Modifier.padding(vertical = 16.dp),
        textAlign = TextAlign.Center,
    )
    Button(onClick = onStart) { Text("Начать") }
}
