package com.example.healthdiary.presentation.stats

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthdiary.domain.rules.SLEEP_GOAL_HOURS
import com.example.healthdiary.domain.rules.STEPS_GOAL
import com.example.healthdiary.domain.rules.WATER_GOAL_ML
import com.example.healthdiary.domain.rules.healthScore
import com.example.healthdiary.domain.rules.weekReport
import com.example.healthdiary.presentation.common.BarChart
import com.example.healthdiary.presentation.common.Section
import com.example.healthdiary.presentation.common.TrendChart
import kotlinx.coroutines.launch

private const val SLEEP_CHART_MAX_HOURS = 12f
private const val MOOD_MAX = 5f
private const val SCORE_MAX = 100f
private const val GOOD_SCORE = 80f
private const val PULSE_CHART_MAX = 120f
private const val STEPS_CHART_MAX = 12_000f
private const val COFFEE_CHART_MAX = 6f

@Composable
fun StatsScreen(modifier: Modifier = Modifier, model: StatsViewModel = viewModel()) {
    val week by model.week.collectAsState()
    val weekInsight by model.insight.collectAsState()
    val correlations by model.correlations.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LazyColumn(
        modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        weekInsight?.let { text -> item { Section("Разбор недели от ИИ") { Text(text) } } }
        correlations?.let { text -> item { Section("Что влияет на самочувствие") { Text(text) } } }
        item {
            BarChart(
                "Индекс дня",
                "из 100",
                week,
                MaterialTheme.colorScheme.primary,
                SCORE_MAX,
                GOOD_SCORE,
            ) {
                healthScore(it).toFloat()
            }
        }
        item {
            BarChart(
                "Вода за неделю",
                "мл",
                week,
                MaterialTheme.colorScheme.primary,
                WATER_GOAL_ML.toFloat(),
                WATER_GOAL_ML.toFloat(),
            ) {
                it.waterMl.toFloat()
            }
        }
        item {
            BarChart(
                "Сон за неделю",
                "ч",
                week,
                MaterialTheme.colorScheme.tertiary,
                SLEEP_CHART_MAX_HOURS,
                SLEEP_GOAL_HOURS,
            ) {
                it.sleepHours
            }
        }
        item {
            BarChart(
                "Шаги за неделю",
                "шагов",
                week,
                MaterialTheme.colorScheme.secondary,
                STEPS_CHART_MAX,
                STEPS_GOAL.toFloat(),
            ) {
                it.steps.toFloat()
            }
        }
        item {
            BarChart(
                "Кофе за неделю",
                "чашек",
                week,
                MaterialTheme.colorScheme.error,
                COFFEE_CHART_MAX,
            ) {
                it.coffee.toFloat()
            }
        }
        item {
            BarChart(
                "Самочувствие за неделю",
                "из 5",
                week,
                MaterialTheme.colorScheme.secondary,
                MOOD_MAX,
            ) {
                it.mood.toFloat()
            }
        }
        if (week.any { it.weightKg > 0f }) {
            item { TrendChart("Вес за неделю", "кг", week) { it.weightKg } }
        }
        if (week.any { it.pulse > 0 }) {
            item {
                BarChart(
                    "Пульс за неделю",
                    "уд/мин",
                    week,
                    MaterialTheme.colorScheme.error,
                    PULSE_CHART_MAX,
                ) {
                    it.pulse.toFloat()
                }
            }
        }
        item {
            FilledTonalButton(
                onClick = {
                    scope.launch {
                        val pdf =
                            Intent(Intent.ACTION_SEND)
                                .setType("application/pdf")
                                .putExtra(Intent.EXTRA_STREAM, model.report())
                                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        context.startActivity(Intent.createChooser(pdf, null))
                    }
                }
            ) {
                Icon(Icons.Filled.Description, contentDescription = null, Modifier.size(18.dp))
                Text("Отчёт для врача (PDF)", Modifier.padding(start = 6.dp))
            }
        }
        item {
            FilledTonalButton(
                onClick = {
                    val send =
                        Intent(Intent.ACTION_SEND)
                            .setType("text/plain")
                            .putExtra(Intent.EXTRA_TEXT, weekReport(week))
                    context.startActivity(Intent.createChooser(send, null))
                }
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, Modifier.size(18.dp))
                Text("Поделиться неделей", Modifier.padding(start = 6.dp))
            }
        }
    }
}
