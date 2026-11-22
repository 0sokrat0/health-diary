package com.example.healthdiary.feature.today

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.healthdiary.core.data.adviceFor
import com.example.healthdiary.core.data.sleepVerdict
import com.example.healthdiary.core.ui.DropAnimation
import com.example.healthdiary.core.ui.MoodFace
import com.example.healthdiary.core.ui.ProgressRing
import com.example.healthdiary.core.ui.R
import com.example.healthdiary.core.ui.Section
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val SLEEP_RING_MAX_HOURS = 9f
private val MOOD_NAMES = listOf("Не отмечено", "Плохо", "Так себе", "Нормально", "Хорошо", "Отлично")

@Composable
fun TodayScreen(modifier: Modifier = Modifier, model: TodayViewModel = viewModel()) {
    val state by model.state.collectAsState()
    LazyColumn(modifier.padding(horizontal = 16.dp), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Hero(state.streak) }
        item { WaterCard(state, model) }
        item { SleepCard(state.day.sleepHours, model) }
        item { MoodCard(state.day.mood, model) }
        item { AdviceCard(state) }
    }
}

private fun greeting(hour: Int) = when {
    hour < 6 -> "Доброй ночи"
    hour < 12 -> "Доброе утро"
    hour < 18 -> "Добрый день"
    else -> "Добрый вечер"
}

/** Шапка: картинка загружается Coil, поверх приветствие, дата, серия дней и капля Lottie. */
@Composable
private fun Hero(streak: Int) = Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(24.dp))) {
    AsyncImage(R.drawable.banner, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
    Column(Modifier.align(Alignment.CenterStart).padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(greeting(LocalTime.now().hour), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
        Text(
            LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ru"))).replaceFirstChar { it.uppercase() },
            color = Color.White,
        )
        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.22f)) {
            Text(
                if (streak > 0) "Серия: $streak дн. с нормой воды" else "Выполните норму воды, чтобы начать серию",
                Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
            )
        }
    }
    DropAnimation(Modifier.align(Alignment.CenterEnd).size(96.dp))
}

@Composable
private fun WaterCard(state: TodayState, model: TodayViewModel) = Section("Вода") {
    val water = state.day.waterMl
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        ProgressRing(water / state.goalMl.toFloat(), MaterialTheme.colorScheme.primary, Modifier.size(150.dp).semantics { contentDescription = "Выпито $water из ${state.goalMl} миллилитров" }) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$water", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text("из ${state.goalMl} мл", style = MaterialTheme.typography.bodySmall)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(150, 250, 500).forEach { ml -> FilledTonalButton(onClick = { model.addWater(ml) }) { Text("+$ml мл") } }
        }
    }
    AnimatedVisibility(water >= state.goalMl) {
        Text("Норма воды на сегодня выполнена!", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    }
    TextButton(onClick = model::resetWater) { Text("Сбросить воду за сегодня") }
}

@Composable
private fun SleepCard(hours: Float, model: TodayViewModel) = Section("Сон") {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        ProgressRing(hours / SLEEP_RING_MAX_HOURS, MaterialTheme.colorScheme.tertiary, Modifier.size(110.dp)) {
            Text("%.1f ч".format(hours), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Column {
            AnimatedContent(sleepVerdict(hours), label = "verdict") { Text(it, style = MaterialTheme.typography.titleMedium) }
            Text("Норма для взрослых: 7–9 часов", style = MaterialTheme.typography.bodySmall)
        }
    }
    Slider(
        value = hours,
        onValueChange = model::setSleep,
        valueRange = 0f..12f,
        steps = 23,
        modifier = Modifier.semantics { contentDescription = "Сон, часов" },
    )
}

@Composable
private fun MoodCard(mood: Int, model: TodayViewModel) = Section("Самочувствие") {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        (1..5).forEach { level ->
            Box(
                Modifier.size(52.dp).clip(CircleShape).selectable(mood == level, role = Role.RadioButton, onClick = { model.setMood(level) })
                    .semantics { contentDescription = "Самочувствие $level из 5, ${MOOD_NAMES[level]}" },
                contentAlignment = Alignment.Center,
            ) { MoodFace(level, mood == level) }
        }
    }
    AnimatedContent(MOOD_NAMES[mood], Modifier.align(Alignment.CenterHorizontally), label = "mood") {
        Text(it, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun AdviceCard(state: TodayState) = Section("Совет на сегодня", Modifier.animateContentSize()) {
    adviceFor(state.day, state.goalMl).forEach { Text("• $it") }
}
