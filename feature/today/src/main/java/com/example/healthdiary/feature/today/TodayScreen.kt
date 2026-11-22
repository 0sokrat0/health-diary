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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.healthdiary.core.data.Day
import com.example.healthdiary.core.data.STEPS_GOAL
import com.example.healthdiary.core.data.WATER_GOAL_ML
import com.example.healthdiary.core.data.adviceFor
import com.example.healthdiary.core.data.sleepVerdict
import com.example.healthdiary.core.ui.AiCard
import com.example.healthdiary.core.ui.LottieIcon
import com.example.healthdiary.core.ui.MOOD_NAMES
import com.example.healthdiary.core.ui.MoodPicker
import com.example.healthdiary.core.ui.ProgressRing
import com.example.healthdiary.core.ui.R
import com.example.healthdiary.core.ui.Section
import com.example.healthdiary.core.ui.SleepSlider
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val SLEEP_RING_MAX_HOURS = 9f
private val WATER_PORTIONS_ML = listOf(150, 250, 500)

@Composable
fun TodayScreen(modifier: Modifier = Modifier, model: TodayViewModel = viewModel()) {
    val day by model.today.collectAsState()
    val lastWaterMl by model.lastWaterMl.collectAsState()
    LazyColumn(modifier.padding(horizontal = 16.dp), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Hero() }
        item { WaterCard(day.waterMl, lastWaterMl, model) }
        item { SleepCard(day.sleepHours, model) }
        item { ActivityCard(day, model) }
        item { MoodCard(day.mood, model) }
        item { AdviceCard(day) }
        item { AiCard("Расшифровка от ИИ", "Обновить", model.ai) }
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
private fun WaterCard(water: Int, lastMl: Int, model: TodayViewModel) = Section("Вода") {
    val haptic = LocalHapticFeedback.current
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        ProgressRing(water / WATER_GOAL_ML.toFloat(), MaterialTheme.colorScheme.primary, Modifier.size(150.dp).semantics { contentDescription = "Выпито $water из $WATER_GOAL_ML миллилитров" }) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$water", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text("из $WATER_GOAL_ML мл", style = MaterialTheme.typography.bodySmall)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            WATER_PORTIONS_ML.forEach { ml ->
                FilledTonalButton(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    model.addWater(ml)
                }) {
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
    AnimatedVisibility(lastMl > 0) {
        TextButton(onClick = model::undoWater) {
            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, Modifier.size(18.dp))
            Text("Отменить +$lastMl мл", Modifier.padding(start = 4.dp))
        }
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
    SleepSlider(hours, model::setSleep)
}

@Composable
private fun ActivityCard(day: Day, model: TodayViewModel) = Section("Движение и кофе") {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        ProgressRing(day.steps / STEPS_GOAL.toFloat(), MaterialTheme.colorScheme.secondary, Modifier.size(110.dp).semantics { contentDescription = "Шагов ${day.steps} из $STEPS_GOAL" }) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.DirectionsWalk, contentDescription = null, Modifier.size(20.dp))
                Text("${day.steps}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.weight(1f)) {
            Text("Шаги из $STEPS_GOAL", style = MaterialTheme.typography.titleSmall)
            Text("Считает шагомер телефона", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(Icons.Filled.Coffee, contentDescription = null)
        Text("Кофе: ${day.coffee}", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        FilledTonalIconButton(onClick = { model.addCoffee(-1) }, modifier = Modifier.semantics { contentDescription = "Убрать чашку кофе" }) { Icon(Icons.Filled.Remove, contentDescription = null) }
        FilledTonalIconButton(onClick = { model.addCoffee(1) }, modifier = Modifier.semantics { contentDescription = "Добавить чашку кофе" }) { Icon(Icons.Filled.Add, contentDescription = null) }
    }
}

@Composable
private fun MoodCard(mood: Int, model: TodayViewModel) = Section("Самочувствие") {
    MoodPicker(mood, model::setMood)
    AnimatedContent(MOOD_NAMES[mood], Modifier.align(Alignment.CenterHorizontally), label = "mood") {
        Text(it, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun AdviceCard(day: Day) = Section("Совет на сегодня", Modifier.animateContentSize()) {
    adviceFor(day).forEach { Text("• $it") }
}
