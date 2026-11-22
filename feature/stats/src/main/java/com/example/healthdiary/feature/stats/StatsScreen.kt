package com.example.healthdiary.feature.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthdiary.core.data.SLEEP_GOAL_HOURS
import com.example.healthdiary.core.data.WATER_GOAL_ML
import com.example.healthdiary.core.ui.BarChart

private const val SLEEP_CHART_MAX_HOURS = 12f
private const val MOOD_MAX = 5f

@Composable
fun StatsScreen(modifier: Modifier = Modifier, model: StatsViewModel = viewModel()) {
    val week by model.week.collectAsState()
    LazyColumn(modifier.padding(horizontal = 16.dp), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { BarChart("Вода за неделю", "мл", week, MaterialTheme.colorScheme.primary, WATER_GOAL_ML.toFloat(), WATER_GOAL_ML.toFloat()) { it.waterMl.toFloat() } }
        item { BarChart("Сон за неделю", "ч", week, MaterialTheme.colorScheme.tertiary, SLEEP_CHART_MAX_HOURS, SLEEP_GOAL_HOURS) { it.sleepHours } }
        item { BarChart("Самочувствие за неделю", "из 5", week, MaterialTheme.colorScheme.secondary, MOOD_MAX) { it.mood.toFloat() } }
    }
}
