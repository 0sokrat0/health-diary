package healthdiary.ui.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val RING_STROKE = 10.dp
private val BAR_STROKE = 8.dp
private val BAR_HEIGHT = 16.dp
private const val RING_WAVES = 10
private const val BAR_WAVELENGTH_DP = 22f
private const val AMPLITUDE_TO_STROKE = 0.26f
private const val TAPER_FRACTION = 0.12f
private const val PHASE_PERIOD_MS = 2600
private const val RING_STEP_DEGREES = 2f
private const val BAR_STEP_PX = 3f
private const val FULL_CIRCLE = 360f

@Composable
private fun wavePhase(): State<Float> {
    if (!animationsEnabled()) return remember { mutableFloatStateOf(0f) }
    return rememberInfiniteTransition(label = "wave")
        .animateFloat(
            0f,
            (2 * PI).toFloat(),
            infiniteRepeatable(tween(PHASE_PERIOD_MS, easing = LinearEasing), RepeatMode.Restart),
            label = "phase",
        )
}

private fun taper(position: Float, length: Float): Float =
    min(1f, min(position, length - position) / (length * TAPER_FRACTION)).coerceAtLeast(0f)

@Composable
fun ProgressRing(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val sweep by animateFloatAsState(progress.coerceIn(0f, 1f), tween(800), label = "ring")
    val phase by wavePhase()
    val track = MaterialTheme.colorScheme.surfaceVariant
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val strokeWidth = RING_STROKE.toPx()
            val amplitude = strokeWidth * AMPLITUDE_TO_STROKE
            val radius = (size.minDimension - strokeWidth) / 2 - amplitude
            val center = Offset(size.width / 2, size.height / 2)
            drawCircle(track, radius, center, style = Stroke(strokeWidth))
            if (sweep <= 0f) return@Canvas
            val sweepDegrees = FULL_CIRCLE * sweep
            val steps = (sweepDegrees / RING_STEP_DEGREES).toInt().coerceAtLeast(2)
            val path = Path()
            for (i in 0..steps) {
                val offsetDegrees = sweepDegrees * i / steps
                val angle = Math.toRadians((-90f + offsetDegrees).toDouble())
                val wave =
                    amplitude *
                        taper(offsetDegrees, sweepDegrees) *
                        sin(RING_WAVES * (offsetDegrees / FULL_CIRCLE) * 2 * PI + phase).toFloat()
                val point =
                    Offset(
                        center.x + (radius + wave) * cos(angle).toFloat(),
                        center.y + (radius + wave) * sin(angle).toFloat(),
                    )
                if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
            }
            drawPath(
                path,
                color,
                style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
        content()
    }
}

@Composable
fun WavyBar(progress: Float, color: Color, modifier: Modifier = Modifier) {
    val fill by animateFloatAsState(progress.coerceIn(0f, 1f), tween(800), label = "bar")
    val phase by wavePhase()
    val track = MaterialTheme.colorScheme.surfaceVariant
    Canvas(modifier.height(BAR_HEIGHT)) {
        val strokeWidth = BAR_STROKE.toPx()
        val amplitude = strokeWidth * AMPLITUDE_TO_STROKE
        val y = size.height / 2
        val inset = strokeWidth / 2
        drawLine(
            track,
            Offset(inset, y),
            Offset(size.width - inset, y),
            strokeWidth,
            StrokeCap.Round,
        )
        if (fill <= 0f) return@Canvas
        val length = (size.width - 2 * inset) * fill
        val wavelength = BAR_WAVELENGTH_DP * density
        val path = Path()
        var x = 0f
        while (true) {
            val wave = amplitude * taper(x, length) * sin(2 * PI * x / wavelength + phase).toFloat()
            if (x == 0f) path.moveTo(inset + x, y + wave) else path.lineTo(inset + x, y + wave)
            if (x >= length) break
            x = min(x + BAR_STEP_PX, length)
        }
        drawPath(
            path,
            color,
            style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
