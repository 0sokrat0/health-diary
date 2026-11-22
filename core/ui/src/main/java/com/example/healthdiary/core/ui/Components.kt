package com.example.healthdiary.core.ui

import androidx.annotation.RawRes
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.RenderMode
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

/** Анимированная иконка из набора Noto Animated Emoji (res/raw); playing = false оставляет первый кадр. */
@Composable
fun LottieIcon(@RawRes res: Int, modifier: Modifier = Modifier, playing: Boolean = true, iterations: Int = LottieConstants.IterateForever) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(res))
    LottieAnimation(composition, modifier, isPlaying = playing, iterations = iterations, renderMode = RenderMode.HARDWARE)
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

private val MOOD_RES = listOf(R.raw.mood_1, R.raw.mood_2, R.raw.mood_3, R.raw.mood_4, R.raw.mood_5)

/** Настроение от 1 до 5: выбранная эмодзи оживает, остальные замирают и бледнеют. */
@Composable
fun MoodFace(level: Int, selected: Boolean, modifier: Modifier = Modifier) {
    val alpha by animateFloatAsState(if (selected) 1f else 0.7f, label = "face")
    LottieIcon(MOOD_RES[level - 1], modifier.size(44.dp).alpha(alpha), playing = selected)
}
