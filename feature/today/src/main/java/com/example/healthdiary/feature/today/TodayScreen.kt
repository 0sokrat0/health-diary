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
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.delay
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
import com.example.healthdiary.core.data.SYMPTOM_TAGS
import com.example.healthdiary.core.data.adviceFor
import com.example.healthdiary.core.data.bmi
import com.example.healthdiary.core.data.bmiCategory
import com.example.healthdiary.core.data.normalWeightRange
import com.example.healthdiary.core.data.healthScore
import com.example.healthdiary.core.data.scoreVerdict
import com.example.healthdiary.core.data.symptomList
import com.example.healthdiary.core.data.sleepVerdict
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
private const val WEIGHT_STEP_KG = 0.5f
private const val START_WEIGHT_KG = 70f
private const val BMI_SCALE_MIN = 15f
private const val BMI_SCALE_MAX = 40f
private const val MIN_HEIGHT_CM = 100
private const val MAX_HEIGHT_CM = 250
private const val MAX_NOTE = 300
private const val NOTE_SAVE_DELAY_MS = 600L
private val WATER_PORTIONS_ML = listOf(150, 250, 500)

@Composable
fun TodayScreen(modifier: Modifier = Modifier, model: TodayViewModel = viewModel()) {
    val day by model.today.collectAsState()
    val lastWaterMl by model.lastWaterMl.collectAsState()
    val scoreDelta by model.scoreDelta.collectAsState()
    val insight by model.insight.collectAsState()
    LazyColumn(modifier.padding(horizontal = 16.dp), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Hero() }
        item { ScoreCard(day, scoreDelta) }
        item { WaterCard(day.waterMl, lastWaterMl, model) }
        item { SleepCard(day.sleepHours, model) }
        item { ActivityCard(day, model) }
        item { MoodCard(day.mood, model) }
        item { WeightCard(day.weightKg, model) }
        item { SymptomsCard(day, model) }
        item { AdviceCard(day) }
        insight?.let { text -> item { Section("Расшифровка от ИИ") { Text(text) } } }
    }
}

/** Время суток: от него зависят приветствие, картинка шапки, анимированная эмодзи и фразы. */
private enum class DayPart(val greeting: String, val banner: Int, val emoji: Int, val phrases: List<String>) {
    NIGHT(
        "Доброй ночи", R.drawable.banner_night, R.raw.emoji_moon,
        listOf("Сон важнее всего: телефон лучше отложить.", "Ночью организм восстанавливается, дайте ему поспать.", "Стакан воды и в постель, остальное подождёт."),
    ),
    MORNING(
        "Доброе утро", R.drawable.banner_morning, R.raw.emoji_sunrise,
        listOf("Начните день со стакана воды.", "Оцените, как вы выспались, ползунок ниже.", "Утренняя прогулка поможет проснуться."),
    ),
    DAY(
        "Добрый день", R.drawable.banner_day, R.raw.emoji_sun,
        listOf("Пейте воду по глотку, не откладывая на вечер.", "Встаньте и пройдитесь: шагомер уже считает.", "Кофе лучше запивать стаканом воды."),
    ),
    EVENING(
        "Добрый вечер", R.drawable.banner_evening, R.raw.emoji_sunset,
        listOf("Подведите итоги дня: вода, шаги, самочувствие.", "Не пейте много воды перед сном, но норму закройте.", "Вечерний свет и без экранов готовят ко сну."),
    ),
}

private fun dayPart(hour: Int) = when {
    hour < 6 -> DayPart.NIGHT
    hour < 12 -> DayPart.MORNING
    hour < 18 -> DayPart.DAY
    else -> DayPart.EVENING
}

/** Шапка: картинка и эмодзи зависят от времени суток, фраза меняется от дня к дню. */
@Composable
private fun Hero() {
    val part = dayPart(LocalTime.now().hour)
    val phrase = part.phrases[LocalDate.now().dayOfYear % part.phrases.size]
    Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(24.dp))) {
        AsyncImage(part.banner, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        Column(Modifier.align(Alignment.CenterStart).padding(start = 20.dp, end = 120.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(part.greeting, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
            Text(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru"))).replaceFirstChar { it.uppercase() }, color = Color.White)
            Text(phrase, style = MaterialTheme.typography.bodyMedium, color = Color.White)
        }
        LottieIcon(part.emoji, Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).size(100.dp))
    }
}

@Composable
private fun ScoreCard(day: Day, delta: Int?) = Section("Индекс дня") {
    val score = healthScore(day)
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        ProgressRing(score / 100f, MaterialTheme.colorScheme.primary, Modifier.size(110.dp).semantics { contentDescription = "Индекс дня $score из 100" }) {
            Text("$score", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AnimatedContent(scoreVerdict(score), label = "score") { Text(it, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
            Text(
                when {
                    delta == null -> "Вчера записей не было, сравнить не с чем."
                    delta > 0 -> "На $delta выше, чем вчера."
                    delta < 0 -> "На ${-delta} ниже, чем вчера."
                    else -> "Как вчера."
                },
            )
            Text("Вода, сон, шаги и самочувствие, лишний кофе снижает.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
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
                Icon(Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null, Modifier.size(20.dp))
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
private fun WeightCard(weightKg: Float, model: TodayViewModel) = Section("Вес и ИМТ") {
    val lastWeight by model.lastWeightKg.collectAsState()
    val heightCm by model.heightCm.collectAsState()
    var heightDialog by remember { mutableStateOf(false) }
    val weight = if (weightKg > 0f) weightKg else lastWeight
    val index = bmi(weight, heightCm)
    val base = if (weight > 0f) weight else START_WEIGHT_KG
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(if (weight > 0f) "%.1f кг".format(weight) else "вес не отмечен", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(if (weightKg > 0f || weight == 0f) "сегодня" else "последняя запись", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        FilledTonalIconButton(onClick = { model.setWeight(base - WEIGHT_STEP_KG) }, modifier = Modifier.semantics { contentDescription = "Уменьшить вес" }) { Icon(Icons.Filled.Remove, contentDescription = null) }
        FilledTonalIconButton(onClick = { model.setWeight(base + WEIGHT_STEP_KG) }, modifier = Modifier.semantics { contentDescription = "Увеличить вес" }) { Icon(Icons.Filled.Add, contentDescription = null) }
    }
    when {
        heightCm == 0 -> Text("Укажите рост, чтобы увидеть ИМТ", style = MaterialTheme.typography.bodyMedium)
        index == 0f -> Text("Отметьте вес, чтобы увидеть ИМТ", style = MaterialTheme.typography.bodyMedium)
        else -> {
            Text("ИМТ %.1f: ${bmiCategory(index)}".format(index), style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(progress = { ((index - BMI_SCALE_MIN) / (BMI_SCALE_MAX - BMI_SCALE_MIN)).coerceIn(0f, 1f) }, Modifier.fillMaxWidth())
            val normal = normalWeightRange(heightCm)
            Text("Норма для роста $heightCm см: %.0f–%.0f кг".format(normal.start, normal.endInclusive), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    TextButton(onClick = { heightDialog = true }) { Text(if (heightCm > 0) "Рост: $heightCm см" else "Указать рост") }
    if (heightDialog) HeightDialog(heightCm, onSave = model::saveHeight, onDismiss = { heightDialog = false })
}

@Composable
private fun HeightDialog(current: Int, onSave: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(if (current > 0) "$current" else "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Рост, см") },
        text = { OutlinedTextField(text, { text = it.filter(Char::isDigit).take(3) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)) },
        confirmButton = { TextButton(onClick = { onSave(text.toIntOrNull() ?: 0); onDismiss() }, enabled = text.toIntOrNull() in MIN_HEIGHT_CM..MAX_HEIGHT_CM) { Text("Сохранить") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SymptomsCard(day: Day, model: TodayViewModel) = Section("Симптомы и заметка") {
    val selected = day.symptomList()
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SYMPTOM_TAGS.forEach { tag -> FilterChip(selected = tag in selected, onClick = { model.toggleSymptom(tag) }, label = { Text(tag) }) }
    }
    var note by remember(day.date) { mutableStateOf(day.note) }
    LaunchedEffect(note) {
        delay(NOTE_SAVE_DELAY_MS) // пишем в базу, когда человек перестал печатать
        if (note != day.note) model.setNote(note)
    }
    OutlinedTextField(note, { note = it.take(MAX_NOTE) }, Modifier.fillMaxWidth(), label = { Text("Заметка к дню") }, minLines = 2)
}

@Composable
private fun AdviceCard(day: Day) = Section("Совет на сегодня", Modifier.animateContentSize()) {
    adviceFor(day).forEach { Text("• $it") }
}
