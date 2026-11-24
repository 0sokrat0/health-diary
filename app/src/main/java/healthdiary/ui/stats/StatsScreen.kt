package healthdiary.ui.stats

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import healthdiary.data.model.Day
import healthdiary.data.model.MOOD_LEVELS
import healthdiary.data.model.SLEEP_GOAL_HOURS
import healthdiary.data.model.SLEEP_MAX_HOURS
import healthdiary.data.model.STEPS_GOAL
import healthdiary.data.model.WATER_GOAL_ML
import healthdiary.domain.week
import healthdiary.ui.common.AdaptiveGrid
import healthdiary.ui.common.BarChart
import healthdiary.ui.common.IconTextButton
import healthdiary.ui.common.InsightState
import healthdiary.ui.common.LocalMetricColors
import healthdiary.ui.common.Section
import healthdiary.ui.common.TrendChart
import healthdiary.ui.common.fullWidthItem
import healthdiary.ui.common.markdown
import java.io.File
import kotlinx.coroutines.launch

private const val SLEEP_CHART_MAX_HOURS = SLEEP_MAX_HOURS.toFloat()
private const val MOOD_MAX = MOOD_LEVELS.toFloat()
private const val SCORE_MAX = 100f
private const val GOOD_SCORE = 80f
private const val PULSE_CHART_MAX = 120f
private const val STEPS_CHART_MAX = 12_000f
private const val COFFEE_CHART_MAX = 6f

private class ChartSpec(
    val title: String,
    val unit: String,
    val color: Color,
    val max: Float,
    val goal: Float? = null,
    val countZero: Boolean = false,
    val value: (Day) -> Float,
)

@Composable
private fun chartSpecs(scoreByDate: Map<String, Float>): List<ChartSpec> {
    val metric = LocalMetricColors.current
    val colors = MaterialTheme.colorScheme
    return listOf(
        ChartSpec("Индекс дня", "из 100", colors.primary, SCORE_MAX, GOOD_SCORE) {
            scoreByDate.getValue(it.date)
        },
        ChartSpec(
            "Вода за неделю",
            "мл",
            metric.water,
            WATER_GOAL_ML.toFloat(),
            WATER_GOAL_ML.toFloat(),
        ) {
            it.waterMl.toFloat()
        },
        ChartSpec("Сон за неделю", "ч", metric.sleep, SLEEP_CHART_MAX_HOURS, SLEEP_GOAL_HOURS) {
            it.sleepHours
        },
        ChartSpec("Шаги за неделю", "шагов", metric.steps, STEPS_CHART_MAX, STEPS_GOAL.toFloat()) {
            it.steps.toFloat()
        },
        ChartSpec("Кофе за неделю", "чашек", metric.coffee, COFFEE_CHART_MAX, countZero = true) {
            it.coffee.toFloat()
        },
        ChartSpec("Самочувствие за неделю", "из $MOOD_LEVELS", colors.secondary, MOOD_MAX) {
            it.mood.toFloat()
        },
    )
}

@Composable
private fun BarChart(spec: ChartSpec, week: List<Day>) {
    BarChart(
        spec.title,
        spec.unit,
        week,
        spec.color,
        spec.max,
        spec.goal,
        spec.countZero,
        spec.value,
    )
}

@Composable
fun StatsScreen(
    modifier: Modifier = Modifier,
    model: StatsViewModel = viewModel(factory = StatsViewModel.Factory),
) {
    val state by model.state.collectAsStateWithLifecycle()
    val week = state.week.days
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val charts = chartSpecs(state.week.scoreByDate)
    val pulseChart =
        ChartSpec("Пульс за неделю", "уд/мин", MaterialTheme.colorScheme.error, PULSE_CHART_MAX) {
            it.pulse.toFloat()
        }
    AdaptiveGrid(modifier) {
        (state.weekInsight as? InsightState.Ready)?.let { ready ->
            fullWidthItem { Section("Разбор недели от ИИ") { Text(markdown(ready.text)) } }
        }
        (state.correlations as? InsightState.Ready)?.let { ready ->
            fullWidthItem { Section("Что влияет на самочувствие") { Text(markdown(ready.text)) } }
        }
        charts.forEach { item { BarChart(it, week) } }
        if (week.any { it.weightKg > 0f }) {
            item { TrendChart("Вес за неделю", "кг", week) { it.weightKg } }
        }
        if (week.any { it.pulse > 0 }) item { BarChart(pulseChart, week) }
        fullWidthItem {
            IconTextButton(Icons.Filled.Description, "Отчёт для врача (PDF)") {
                scope.launch {
                    context.startActivity(pdfChooser(context.reportUri(model.report())))
                }
            }
        }
        fullWidthItem {
            IconTextButton(Icons.Filled.Share, "Поделиться неделей") {
                context.startActivity(textChooser(state.week.report))
            }
        }
    }
}

private fun Context.reportUri(file: File): Uri =
    FileProvider.getUriForFile(this, "$packageName.files", file)

private fun pdfChooser(pdf: Uri): Intent {
    val send =
        Intent(Intent.ACTION_SEND)
            .setType("application/pdf")
            .putExtra(Intent.EXTRA_STREAM, pdf)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    return Intent.createChooser(send, null)
}

private fun textChooser(text: String): Intent {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    return Intent.createChooser(send, null)
}
