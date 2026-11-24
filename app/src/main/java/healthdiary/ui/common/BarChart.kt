package healthdiary.ui.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import healthdiary.R
import healthdiary.data.model.Day
import healthdiary.domain.today
import healthdiary.domain.week
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val BAR_AREA = 100.dp
private val LABEL_AREA = 22.dp
private val BAR_WIDTH = 28.dp
private const val WHOLE_NUMBER_FROM = 100f
private const val NO_SELECTION = -1
private const val MIN_BAR_FRACTION = 0.02f
private const val NOT_REACHED_ALPHA = 0.5f
private const val DIMMED_ALPHA = 0.4f
private const val BAR_ANIMATION_MS = 600
private const val BAR_STAGGER_MS = 60

fun shortDate(date: String) = "${date.substring(8)}.${date.substring(5, 7)}"

private fun format(value: Float) =
    if (value >= WHOLE_NUMBER_FROM || value % 1f == 0f) "%.0f".format(value)
    else "%.1f".format(value)

@Composable
fun BarChart(
    title: String,
    unit: String,
    week: List<Day>,
    color: Color,
    max: Float,
    goal: Float? = null,
    countZero: Boolean = false,
    value: (Day) -> Float,
) {
    Section(title, accent = color) {
        if (week.isEmpty()) {
            EmptyChart()
            return@Section
        }
        var selected by rememberSaveable { mutableIntStateOf(NO_SELECTION) }
        val values = week.map(value)
        val summary =
            week.indices.joinToString("; ") { "${shortDate(week[it].date)}: ${format(values[it])}" }
        Column(Modifier.semantics { contentDescription = "$title. $summary" }) {
            AverageHeader(values.filter { countZero || it > 0f }.average(), unit)
            goal?.let { GoalCaption(values.count { v -> v >= it }, week.size) }
            Spacer(Modifier.height(12.dp))
            Bars(week, values, color, max, goal, selected) {
                selected = if (selected == it) NO_SELECTION else it
            }
            if (selected != NO_SELECTION) {
                val day = week[selected]
                Text(
                    "${weekday(day.date)}, ${shortDate(day.date)}: ${format(values[selected])} $unit",
                    Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun EmptyChart() {
    LottieIcon(R.raw.emoji_drop, Modifier.size(96.dp))
    Text(
        "Пока нет записей: внесите данные на вкладке «Сегодня».",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun AverageHeader(average: Double, unit: String) {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            if (average.isNaN()) "-" else format(average.toFloat()),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "$unit в среднем",
            Modifier.padding(bottom = 4.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GoalCaption(reached: Int, total: Int) {
    Text(
        "Норма выполнена в $reached из $total дней",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun Bars(
    week: List<Day>,
    values: List<Float>,
    color: Color,
    max: Float,
    goal: Float?,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val hint = MaterialTheme.colorScheme.onSurfaceVariant
    val today = LocalDate.now().toString()
    Row(
        Modifier.fillMaxWidth().height(BAR_AREA + LABEL_AREA).drawBehind {
            if (goal != null) {
                val y =
                    size.height -
                        LABEL_AREA.toPx() -
                        BAR_AREA.toPx() * (goal / max).coerceIn(0f, 1f)
                drawLine(
                    hint,
                    Offset(0f, y),
                    Offset(size.width, y),
                    1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                )
            }
        },
        verticalAlignment = Alignment.Bottom,
    ) {
        week.forEachIndexed { index, day ->
            val fraction by
                animateFloatAsState(
                    (values[index] / max).coerceIn(MIN_BAR_FRACTION, 1f),
                    tween(BAR_ANIMATION_MS, delayMillis = index * BAR_STAGGER_MS),
                    label = "bar",
                )
            val reached = goal == null || values[index] >= goal
            val dimmed = selected != NO_SELECTION && selected != index
            val alpha = if (reached) 1f else NOT_REACHED_ALPHA
            Column(
                Modifier.weight(1f).clickable { onSelect(index) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.width(BAR_WIDTH)
                        .height(BAR_AREA * fraction)
                        .background(
                            color.copy(alpha = if (dimmed) alpha * DIMMED_ALPHA else alpha),
                            RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp),
                        )
                )
                Text(
                    weekday(day.date),
                    Modifier.height(LABEL_AREA),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (day.date == today) MaterialTheme.colorScheme.primary else hint,
                    fontWeight = if (day.date == today) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

private fun weekday(date: String): String =
    LocalDate.parse(date).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("ru"))

@Composable
fun TrendChart(title: String, unit: String, week: List<Day>, value: (Day) -> Float) {
    Section(title) {
        val points = week.map { it to value(it) }.filter { it.second > 0f }
        if (points.size < 2) {
            Text(
                "Нужно хотя бы два дня с записью, чтобы построить линию.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Section
        }
        val line = MaterialTheme.colorScheme.primary
        val lo = points.minOf { it.second } - 1f
        val hi = points.maxOf { it.second } + 1f
        androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(100.dp)) {
            val step = size.width / (points.size - 1)
            val offsets = points.mapIndexed { i, p ->
                Offset(i * step, size.height * (1f - (p.second - lo) / (hi - lo)))
            }
            offsets.zipWithNext { a, b -> drawLine(line, a, b, 3.dp.toPx()) }
            offsets.forEach { drawCircle(line, 5.dp.toPx(), it) }
        }
        Text(
            "${shortDate(points.first().first.date)}: ${format(points.first().second)} $unit, " +
                "${shortDate(points.last().first.date)}: ${format(points.last().second)} $unit",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
