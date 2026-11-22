package com.example.healthdiary.feature.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthdiary.core.data.SLEEP_GOAL_HOURS
import com.example.healthdiary.core.ui.BarChart
import com.example.healthdiary.core.ui.DropAnimation
import com.example.healthdiary.core.ui.Section
import com.example.healthdiary.core.ui.shortDate

private const val SLEEP_CHART_MAX_HOURS = 12f
private const val MOOD_MAX = 5f

@Composable
fun StatsScreen(modifier: Modifier = Modifier, model: StatsViewModel = viewModel()) {
    val state by model.state.collectAsState()
    val week = state.week
    LazyColumn(modifier.padding(horizontal = 16.dp), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Section("Серия") {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    DropAnimation(Modifier.size(72.dp))
                    Column {
                        Text("${state.streak}", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                        Text("дней подряд с нормой воды ${state.goalMl} мл")
                    }
                }
            }
        }
        item { Insights(state) }
        item { BarChart("Вода за неделю", "мл", week, MaterialTheme.colorScheme.primary, state.goalMl.toFloat(), state.goalMl.toFloat()) { it.waterMl.toFloat() } }
        item { BarChart("Сон за неделю", "ч", week, MaterialTheme.colorScheme.tertiary, SLEEP_CHART_MAX_HOURS, SLEEP_GOAL_HOURS) { it.sleepHours } }
        item { BarChart("Самочувствие за неделю", "из 5", week, MaterialTheme.colorScheme.secondary, MOOD_MAX) { it.mood.toFloat() } }
    }
}

@Composable
private fun Insights(state: StatsState) = Section("Итоги недели") {
    val week = state.week
    if (week.isEmpty()) {
        Text("Данных пока нет: отметьте воду и сон на вкладке «Сегодня».")
        return@Section
    }
    val bestWater = week.maxBy { it.waterMl }
    val sleeps = week.filter { it.sleepHours > 0 }
    Text("В среднем воды в день: ${week.map { it.waterMl }.average().toInt()} мл")
    Text("Больше всего воды: ${bestWater.waterMl} мл, ${shortDate(bestWater.date)}")
    if (sleeps.isNotEmpty()) Text("В среднем сна: ${"%.1f".format(sleeps.map { it.sleepHours }.average())} ч")
    Text("Дней с выполненной нормой: ${week.count { it.waterMl >= state.goalMl }} из ${week.size}")
}
