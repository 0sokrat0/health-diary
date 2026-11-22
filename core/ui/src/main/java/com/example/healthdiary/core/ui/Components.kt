package com.example.healthdiary.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition

/** Карточка с заголовком: один вид для всех блоков приложения. */
@Composable
fun Section(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) = Card(
    modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        content()
    }
}

/** Капля воды: Lottie-анимация из res/raw. */
@Composable
fun DropAnimation(modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.water_drop))
    LottieAnimation(composition, modifier, iterations = LottieConstants.IterateForever)
}

/** Кольцо прогресса, как в «Здоровье» на iOS: дуга плавно дорастает до нового значения, внутри любое содержимое. */
@Composable
fun ProgressRing(progress: Float, color: Color, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val sweep by animateFloatAsState(progress.coerceIn(0f, 1f), tween(800), label = "ring")
    val track = MaterialTheme.colorScheme.surfaceVariant
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = Stroke(width = size.minDimension * 0.09f, cap = StrokeCap.Round)
            val topLeft = Offset(stroke.width / 2, stroke.width / 2)
            val arc = Size(size.width - stroke.width, size.height - stroke.width)
            drawArc(track, 0f, 360f, false, topLeft, arc, style = stroke)
            if (sweep > 0f) drawArc(color, -90f, 360f * sweep, false, topLeft, arc, style = stroke)
        }
        content()
    }
}

/** Рожица настроения от 1 до 5: рот меняет изгиб, выбранная рожица чуть растёт. */
@Composable
fun MoodFace(level: Int, selected: Boolean, modifier: Modifier = Modifier) {
    val scale by animateFloatAsState(if (selected) 1.2f else 1f, label = "face")
    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(modifier.size(40.dp).scale(scale)) {
        val r = size.minDimension / 2
        drawCircle(color, r - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
        val eye = r * 0.12f
        drawCircle(color, eye, Offset(center.x - r * 0.35f, center.y - r * 0.2f))
        drawCircle(color, eye, Offset(center.x + r * 0.35f, center.y - r * 0.2f))
        val bend = (level - 3) * r * 0.22f // больше нуля улыбка, меньше нуля грусть
        val mouth = Path().apply {
            moveTo(center.x - r * 0.4f, center.y + r * 0.35f)
            quadraticTo(center.x, center.y + r * 0.35f + bend * 2, center.x + r * 0.4f, center.y + r * 0.35f)
        }
        drawPath(mouth, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
    }
}
