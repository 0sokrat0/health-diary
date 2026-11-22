package com.example.healthdiary.feature.stats

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthdiary.core.data.SLEEP_GOAL_HOURS
import com.example.healthdiary.core.data.STEPS_GOAL
import com.example.healthdiary.core.data.WATER_GOAL_ML
import com.example.healthdiary.core.data.weekReport
import com.example.healthdiary.core.ui.AiCard
import com.example.healthdiary.core.ui.BarChart

private const val SLEEP_CHART_MAX_HOURS = 12f
private const val MOOD_MAX = 5f
private const val STEPS_CHART_MAX = 12_000f
private const val COFFEE_CHART_MAX = 6f

@Composable
fun StatsScreen(modifier: Modifier = Modifier, model: StatsViewModel = viewModel()) {
    val week by model.week.collectAsState()
    val context = LocalContext.current
    LazyColumn(modifier.padding(horizontal = 16.dp), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { AiCard("Разбор недели от ИИ", "Разобрать неделю", model.ai) }
        item { BarChart("Вода за неделю", "мл", week, MaterialTheme.colorScheme.primary, WATER_GOAL_ML.toFloat(), WATER_GOAL_ML.toFloat()) { it.waterMl.toFloat() } }
        item { BarChart("Сон за неделю", "ч", week, MaterialTheme.colorScheme.tertiary, SLEEP_CHART_MAX_HOURS, SLEEP_GOAL_HOURS) { it.sleepHours } }
        item { BarChart("Шаги за неделю", "шагов", week, MaterialTheme.colorScheme.secondary, STEPS_CHART_MAX, STEPS_GOAL.toFloat()) { it.steps.toFloat() } }
        item { BarChart("Кофе за неделю", "чашек", week, MaterialTheme.colorScheme.error, COFFEE_CHART_MAX) { it.coffee.toFloat() } }
        item { BarChart("Самочувствие за неделю", "из 5", week, MaterialTheme.colorScheme.secondary, MOOD_MAX) { it.mood.toFloat() } }
        item {
            FilledTonalButton(onClick = {
                val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, weekReport(week))
                context.startActivity(Intent.createChooser(send, null))
            }) {
                Icon(Icons.Filled.Share, contentDescription = null, Modifier.size(18.dp))
                Text("Поделиться неделей", Modifier.padding(start = 6.dp))
            }
        }
    }
}
