package com.example.healthdiary.presentation.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.healthdiary.R
import com.example.healthdiary.domain.model.Day

private val BAR_AREA = 100.dp
private val LABEL_AREA = 18.dp

fun shortDate(date: String) = "${date.substring(8)}.${date.substring(5, 7)}"

private fun format(value: Float) =
    if (value % 1f == 0f) "%.0f".format(value) else "%.1f".format(value)

@Composable
fun BarChart(
    title: String,
    unit: String,
    week: List<Day>,
    color: Color,
    max: Float,
    goal: Float? = null,
    value: (Day) -> Float,
) {
    Section(title) {
        if (week.isEmpty()) {
            LottieIcon(R.raw.emoji_drop, Modifier.size(96.dp).align(Alignment.CenterHorizontally))
            Text(
                "Пока нет записей: внесите данные на вкладке «Сегодня».",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Section
        }
        var selected by remember { mutableIntStateOf(-1) }
        val hint = MaterialTheme.colorScheme.onSurfaceVariant
        val summary = week.joinToString("; ") { "${shortDate(it.date)}: ${format(value(it))}" }

        Box(
            Modifier.fillMaxWidth()
                .height(BAR_AREA + LABEL_AREA)
                .semantics { contentDescription = "$title. $summary" }
                .drawBehind {
                    if (goal != null) {
                        val y = size.height - BAR_AREA.toPx() * (goal / max).coerceIn(0f, 1f)
                        drawLine(
                            hint,
                            Offset(0f, y),
                            Offset(size.width, y),
                            1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                        )
                    }
                }
        ) {
            Row(
                Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom,
            ) {
                week.forEachIndexed { index, day ->
                    val fraction by
                        animateFloatAsState(
                            (value(day) / max).coerceIn(0.02f, 1f),
                            tween(600, delayMillis = index * 60),
                            label = "bar",
                        )
                    val barColor =
                        if (selected == -1 || selected == index) color else color.copy(alpha = 0.4f)
                    Column(
                        Modifier.width(40.dp).clickable {
                            selected = if (selected == index) -1 else index
                        },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            format(value(day)),
                            Modifier.width(40.dp),
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                        )
                        Box(
                            Modifier.width(28.dp)
                                .height(BAR_AREA * fraction)
                                .background(
                                    barColor,
                                    RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp),
                                )
                        )
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            week.forEach {
                Text(
                    shortDate(it.date),
                    Modifier.width(40.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = hint,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Text(
            when {
                selected >= 0 ->
                    "${shortDate(week[selected].date)}: ${format(value(week[selected]))} $unit"
                goal != null -> "Нажмите на столбик, чтобы увидеть день. Пунктир: норма."
                else -> "Нажмите на столбик, чтобы увидеть день."
            },
            style = MaterialTheme.typography.bodySmall,
            color = hint,
        )
    }
}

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
