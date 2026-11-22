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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import com.example.healthdiary.core.data.Day
import com.example.healthdiary.core.data.WATER_GOAL_ML
import com.example.healthdiary.core.data.adviceFor
import com.example.healthdiary.core.data.sleepVerdict
import com.example.healthdiary.core.ui.LottieIcon
import com.example.healthdiary.core.ui.MoodFace
import com.example.healthdiary.core.ui.ProgressRing
import com.example.healthdiary.core.ui.R
import com.example.healthdiary.core.ui.Section
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val SLEEP_RING_MAX_HOURS = 9f
private val WATER_PORTIONS_ML = listOf(150, 250, 500)
private val MOOD_NAMES = listOf("Не отмечено", "Плохо", "Так себе", "Нормально", "Хорошо", "Отлично")

@Composable
fun TodayScreen(modifier: Modifier = Modifier, model: TodayViewModel = viewModel()) {
    val day by model.today.collectAsState()
    LazyColumn(modifier.padding(horizontal = 16.dp), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Hero() }
        item { WaterCard(day.waterMl, model) }
        item { SleepCard(day.sleepHours, model) }
        item { MoodCard(day.mood, model) }
        item { AdviceCard(day) }
    }
}

private fun greeting(hour: Int) = when {
    hour < 6 -> "Доброй ночи"
    hour < 12 -> "Доброе утро"
    hour < 18 -> "Добрый день"
    else -> "Добрый вечер"
}

/** Шапка: картинка загружается Coil, поверх приветствие, дата и анимированная капля. */
@Composable
private fun Hero() = Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(24.dp))) {
    AsyncImage(R.drawable.banner, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
    Column(Modifier.align(Alignment.CenterStart).padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(greeting(LocalTime.now().hour), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
        Text(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ru"))).replaceFirstChar { it.uppercase() }, color = Color.White)
    }
    LottieIcon(R.raw.emoji_drop, Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).size(110.dp))
}

@Composable
private fun WaterCard(water: Int, model: TodayViewModel) = Section("Вода") {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        ProgressRing(water / WATER_GOAL_ML.toFloat(), MaterialTheme.colorScheme.primary, Modifier.size(150.dp).semantics { contentDescription = "Выпито $water из $WATER_GOAL_ML миллилитров" }) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$water", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text("из $WATER_GOAL_ML мл", style = MaterialTheme.typography.bodySmall)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            WATER_PORTIONS_ML.forEach { ml ->
                FilledTonalButton(onClick = { model.addWater(ml) }) {
                    Icon(Icons.Filled.Add, contentDescription = null, Modifier.size(18.dp))
                    Text("$ml мл", Modifier.padding(start = 4.dp))
                }
            }
        }
    }
    AnimatedVisibility(water >= WATER_GOAL_ML) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LottieIcon(R.raw.emoji_party, Modifier.size(48.dp), iterations = 1)
            Text("Норма воды выполнена!", Modifier.padding(start = 8.dp), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
    TextButton(onClick = model::resetWater) {
        Icon(Icons.Filled.RestartAlt, contentDescription = null, Modifier.size(18.dp))
        Text("Сбросить", Modifier.padding(start = 4.dp))
    }
}

@Composable
private fun SleepCard(hours: Float, model: TodayViewModel) = Section("Сон") {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        ProgressRing(hours / SLEEP_RING_MAX_HOURS, MaterialTheme.colorScheme.tertiary, Modifier.size(110.dp)) {
            Text("%.1f ч".format(hours), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f)) {
            AnimatedContent(sleepVerdict(hours), label = "verdict") { Text(it, style = MaterialTheme.typography.titleMedium) }
            Text("Норма: 7–9 часов", style = MaterialTheme.typography.bodySmall)
        }
        LottieIcon(R.raw.emoji_sleep, Modifier.size(64.dp))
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
                Modifier.size(56.dp).clip(CircleShape).selectable(mood == level, role = Role.RadioButton, onClick = { model.setMood(level) })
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
private fun AdviceCard(day: Day) = Section("Совет на сегодня", Modifier.animateContentSize()) {
    adviceFor(day).forEach { Text("• $it") }
}
