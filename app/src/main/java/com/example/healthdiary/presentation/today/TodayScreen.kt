package com.example.healthdiary.presentation.today

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthdiary.R
import com.example.healthdiary.domain.model.Day
import com.example.healthdiary.domain.rules.STEPS_GOAL
import com.example.healthdiary.domain.rules.WATER_GOAL_ML
import com.example.healthdiary.domain.rules.adviceFor
import com.example.healthdiary.domain.rules.healthScore
import com.example.healthdiary.domain.rules.scoreVerdict
import com.example.healthdiary.domain.rules.sleepVerdict
import com.example.healthdiary.presentation.common.AdaptiveGrid
import com.example.healthdiary.presentation.common.CollapsibleSection
import com.example.healthdiary.presentation.common.LocalMetricColors
import com.example.healthdiary.presentation.common.LottieIcon
import com.example.healthdiary.presentation.common.MOOD_NAMES
import com.example.healthdiary.presentation.common.MoodPicker
import com.example.healthdiary.presentation.common.ProgressRing
import com.example.healthdiary.presentation.common.Section
import com.example.healthdiary.presentation.common.SleepSlider
import com.example.healthdiary.presentation.common.fullWidthItem
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter

private const val SLEEP_RING_MAX_HOURS = 9f

internal enum class TodayItem(val index: Int) {
    Water(4),
    Sleep(5),
    Activity(6),
}

private const val DEFAULT_WATER_PORTION_ML = 250
private const val CONFETTI_DURATION_MS = 3000L
private val CONFETTI_PARTIES =
    listOf(
        Party(
            speed = 0f,
            maxSpeed = 30f,
            damping = 0.9f,
            spread = 360,
            colors = listOf(0x7DD3FC, 0x5EEAD4, 0xC4B5FD, 0x86EFAC, 0xFCD34D),
            emitter = Emitter(duration = 120, TimeUnit.MILLISECONDS).max(120),
            position = Position.Relative(0.5, 0.25),
        )
    )
private val WATER_PORTIONS_ML = listOf(150, 250, 500)

@Composable
fun TodayScreen(modifier: Modifier = Modifier, model: TodayViewModel = viewModel()) {
    val day by model.today.collectAsState()
    val lastWaterMl by model.lastWaterMl.collectAsState()
    val scoreDelta by model.scoreDelta.collectAsState()
    val insight by model.insight.collectAsState()
    val challenge by model.challenge.collectAsState()
    val streak by model.streak.collectAsState()
    val grid = rememberLazyStaggeredGridState()
    val scope = rememberCoroutineScope()
    var celebrating by remember { mutableStateOf(false) }
    var previousWater by remember { mutableIntStateOf(-1) }
    LaunchedEffect(day.waterMl) {
        if (previousWater in 0 until WATER_GOAL_ML && day.waterMl >= WATER_GOAL_ML) {
            celebrating = true
            delay(CONFETTI_DURATION_MS)
            celebrating = false
        }
        previousWater = day.waterMl
    }
    Box(modifier) {
        AdaptiveGrid(Modifier, state = grid) {
            fullWidthItem { Hero() }
            fullWidthItem {
                SummaryRow(day) { item -> scope.launch { grid.animateScrollToItem(item.index) } }
            }
            item { ScoreCard(day, scoreDelta) }
            item { ChallengeCard(challenge, streak) }
            item { WaterCard(day.waterMl, lastWaterMl, model) }
            item { SleepCard(day.sleepHours, model) }
            item { ActivityCard(day, model) }
            item { MoodCard(day.mood, model) }
            item { WeightCard(day.weightKg, model) }
            item { SymptomsCard(day, model) }
            item { AdviceCard(day) }
            insight?.let { text -> fullWidthItem { Section("Расшифровка от ИИ") { Text(text) } } }
        }
        if (celebrating) {
            KonfettiView(Modifier.fillMaxSize(), parties = CONFETTI_PARTIES)
        }
    }
}

@Composable
private fun ScoreCard(day: Day, delta: Int?) {
    Section("Индекс дня") {
        val score = healthScore(day)
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressRing(
                score / 100f,
                MaterialTheme.colorScheme.primary,
                Modifier.size(110.dp).semantics { contentDescription = "Индекс дня $score из 100" },
            ) {
                Text(
                    "$score",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AnimatedContent(scoreVerdict(score), label = "score") {
                    Text(
                        it,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    when {
                        delta == null -> "Вчера записей не было, сравнить не с чем."
                        delta > 0 -> "На $delta выше, чем вчера."
                        delta < 0 -> "На ${-delta} ниже, чем вчера."
                        else -> "Как вчера."
                    }
                )
                Text(
                    "Вода, сон, шаги и самочувствие, лишний кофе снижает.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WaterCard(water: Int, lastMl: Int, model: TodayViewModel) {
    Section("Вода", accent = LocalMetricColors.current.water) {
        val haptic = LocalHapticFeedback.current
        var portion by rememberSaveable { mutableIntStateOf(DEFAULT_WATER_PORTION_ML) }
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressRing(
                water / WATER_GOAL_ML.toFloat(),
                LocalMetricColors.current.water,
                Modifier.size(150.dp).semantics {
                    contentDescription = "Выпито $water из $WATER_GOAL_ML миллилитров"
                },
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "$water",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text("из $WATER_GOAL_ML мл", style = MaterialTheme.typography.bodySmall)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    WATER_PORTIONS_ML.forEachIndexed { index, ml ->
                        SegmentedButton(
                            selected = ml == portion,
                            onClick = { portion = ml },
                            shape =
                                SegmentedButtonDefaults.itemShape(index, WATER_PORTIONS_ML.size),
                            icon = {},
                            label = { Text("$ml") },
                        )
                    }
                }
                FilledTonalButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        model.addWater(portion)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, Modifier.size(18.dp))
                    Text("$portion мл", Modifier.padding(start = 4.dp))
                }
            }
        }
        AnimatedVisibility(water >= WATER_GOAL_ML) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LottieIcon(R.raw.emoji_party, Modifier.size(48.dp), iterations = 1)
                Text(
                    "Норма воды выполнена!",
                    Modifier.padding(start = 8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        AnimatedVisibility(lastMl > 0) {
            TextButton(onClick = model::undoWater) {
                Icon(
                    Icons.AutoMirrored.Filled.Undo,
                    contentDescription = null,
                    Modifier.size(18.dp),
                )
                Text("Отменить +$lastMl мл", Modifier.padding(start = 4.dp))
            }
        }
    }
}

@Composable
private fun SleepCard(hours: Float, model: TodayViewModel) {
    Section("Сон", accent = LocalMetricColors.current.sleep) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressRing(
                hours / SLEEP_RING_MAX_HOURS,
                LocalMetricColors.current.sleep,
                Modifier.size(110.dp),
            ) {
                Text(
                    "%.1f ч".format(hours),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(Modifier.weight(1f)) {
                AnimatedContent(sleepVerdict(hours), label = "verdict") {
                    Text(it, style = MaterialTheme.typography.titleMedium)
                }
                Text("Норма: 7-9 часов", style = MaterialTheme.typography.bodySmall)
            }
            LottieIcon(R.raw.emoji_sleep, Modifier.size(64.dp))
        }
        SleepSlider(hours, model::setSleep)
    }
}

@Composable
private fun ActivityCard(day: Day, model: TodayViewModel) {
    Section("Движение и кофе", accent = LocalMetricColors.current.steps) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressRing(
                day.steps / STEPS_GOAL.toFloat(),
                LocalMetricColors.current.steps,
                Modifier.size(110.dp).semantics {
                    contentDescription = "Шагов ${day.steps} из $STEPS_GOAL"
                },
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.AutoMirrored.Filled.DirectionsWalk,
                        contentDescription = null,
                        Modifier.size(20.dp),
                    )
                    Text(
                        "${day.steps}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Text("Шаги из $STEPS_GOAL", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Считает шагомер телефона",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                Icons.Filled.Coffee,
                contentDescription = null,
                tint = LocalMetricColors.current.coffee,
            )
            Text(
                "Кофе: ${day.coffee}",
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
            )
            FilledTonalIconButton(
                onClick = { model.addCoffee(-1) },
                modifier = Modifier.semantics { contentDescription = "Убрать чашку кофе" },
            ) {
                Icon(Icons.Filled.Remove, contentDescription = null)
            }
            FilledTonalIconButton(
                onClick = { model.addCoffee(1) },
                modifier = Modifier.semantics { contentDescription = "Добавить чашку кофе" },
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
            }
        }
    }
}

@Composable
private fun MoodCard(mood: Int, model: TodayViewModel) {
    Section("Самочувствие") {
        MoodPicker(mood, model::setMood)
        AnimatedContent(
            MOOD_NAMES[mood],
            Modifier.align(Alignment.CenterHorizontally),
            label = "mood",
        ) {
            Text(it, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun AdviceCard(day: Day) {
    CollapsibleSection("Совет на сегодня") {
        adviceFor(day).forEach { Text("• $it") }
    }
}
