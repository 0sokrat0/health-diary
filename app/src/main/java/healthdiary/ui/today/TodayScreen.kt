package healthdiary.ui.today

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Celebration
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import healthdiary.data.model.Day
import healthdiary.data.model.STEPS_GOAL
import healthdiary.data.model.ThemeMode
import healthdiary.data.model.WATER_GOAL_ML
import healthdiary.domain.lastWeightKg
import healthdiary.domain.scoreVerdict
import healthdiary.domain.sleepVerdict
import healthdiary.ui.common.AdaptiveGrid
import healthdiary.ui.common.CollapsibleSection
import healthdiary.ui.common.InsightState
import healthdiary.ui.common.LocalMetricColors
import healthdiary.ui.common.MOOD_NAMES
import healthdiary.ui.common.Mascot
import healthdiary.ui.common.MascotMood
import healthdiary.ui.common.MoodPicker
import healthdiary.ui.common.ProgressRing
import healthdiary.ui.common.Section
import healthdiary.ui.common.SleepSlider
import healthdiary.ui.common.fullWidthItem
import healthdiary.ui.common.markdown
import kotlinx.coroutines.launch

private const val SLEEP_RING_MAX_HOURS = 9f

internal enum class TodayItem(val index: Int) {
    Water(5),
    Sleep(6),
    Activity(7),
}

private const val DEFAULT_WATER_PORTION_ML = 250
private val WATER_PORTIONS_ML = listOf(150, 250, 500)

@Composable
fun TodayScreen(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
    model: TodayViewModel = viewModel(factory = TodayViewModel.Factory),
) {
    val state by model.state.collectAsStateWithLifecycle()
    val day = state.day
    val grid = rememberLazyStaggeredGridState()
    val scope = rememberCoroutineScope()
    Box(modifier) {
        AdaptiveGrid(Modifier, state = grid) {
            fullWidthItem { ThemeSwitch(themeMode, onThemeChange) }
            fullWidthItem { Hero() }
            fullWidthItem {
                SummaryRow(day) { item -> scope.launch { grid.animateScrollToItem(item.index) } }
            }
            item { ScoreCard(state.progress.score, state.progress.scoreDelta) }
            item { ChallengeCard(state.progress.challenge, state.progress.streak) }
            item { WaterCard(day.waterMl, state.lastWaterMl, model::addWater, model::undoWater) }
            item { SleepCard(day.sleepHours, model::setSleep) }
            item { ActivityCard(day, model::addCoffee) }
            item { MoodCard(day.mood, model::setMood) }
            item {
                WeightCard(
                    day.weightKg,
                    state.progress.lastWeightKg,
                    state.heightCm,
                    model::setWeight,
                    model::saveHeight,
                )
            }
            item { SymptomsCard(day, model::toggleSymptom, model::setNote) }
            item { AdviceCard(state.progress.advice) }
            (state.insight as? InsightState.Ready)?.let { ready ->
                fullWidthItem { Section("Люми о вашем дне") { Text(markdown(ready.text)) } }
            }
        }
        WaterCelebration(day.waterMl)
    }
}

@Composable
private fun ScoreCard(score: Int, delta: Int?) {
    Section("Индекс дня") {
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
                        delta == null -> "Вчера записей не было."
                        delta > 0 -> "На $delta выше, чем вчера."
                        delta < 0 -> "На ${-delta} ниже, чем вчера."
                        else -> "Как вчера."
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WaterCard(
    water: Int,
    lastMl: Int,
    onAdd: (Int) -> Unit,
    onUndo: () -> Unit,
) {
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
                        onAdd(portion)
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
                Icon(
                    Icons.Filled.Celebration,
                    contentDescription = null,
                    Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "Норма воды выполнена!",
                    Modifier.padding(start = 8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        AnimatedVisibility(lastMl > 0) {
            TextButton(onClick = onUndo) {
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
private fun SleepCard(hours: Float, onChange: (Float) -> Unit) {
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
            Mascot(mood = MascotMood.SLEEPY, size = 64.dp)
        }
        SleepSlider(hours, onChange)
    }
}

@Composable
private fun ActivityCard(day: Day, onCoffee: (Int) -> Unit) {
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
                onClick = { onCoffee(-1) },
                modifier = Modifier.semantics { contentDescription = "Убрать чашку кофе" },
            ) {
                Icon(Icons.Filled.Remove, contentDescription = null)
            }
            FilledTonalIconButton(
                onClick = { onCoffee(1) },
                modifier = Modifier.semantics { contentDescription = "Добавить чашку кофе" },
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
            }
        }
    }
}

@Composable
private fun MoodCard(mood: Int, onChange: (Int) -> Unit) {
    Section("Самочувствие") {
        MoodPicker(mood, onChange)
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
private fun AdviceCard(advice: List<String>) {
    CollapsibleSection("Совет на сегодня") {
        advice.forEach { Text("• $it") }
    }
}
