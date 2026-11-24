package healthdiary.ui.common

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class MascotMood {
    HAPPY,
    SLEEPY,
    CHEER,
    THINKING,
}

private val BodyTop = Color(0xFFE4D8FF)
private val BodyBottom = Color(0xFFB79CFF)
private val Ink = Color(0xFF2A1A5E)
private val Cheek = Color(0xFFFF9EC4)
private val Gold = Color(0xFFFFC94D)
private const val BOB_MILLIS = 1800
private const val BOB_AMPLITUDE = 0.03f

/** Люми: добрый призрак, друг и проводник по приложению. */
@Composable
fun Mascot(
    modifier: Modifier = Modifier,
    mood: MascotMood = MascotMood.HAPPY,
    size: Dp = 96.dp,
) {
    val bob =
        if (animationsEnabled()) {
            val transition = rememberInfiniteTransition(label = "mascot")
            val offset by
                transition.animateFloat(
                    0f,
                    1f,
                    infiniteRepeatable(tween(BOB_MILLIS), RepeatMode.Reverse),
                    label = "bob",
                )
            offset
        } else {
            0f
        }
    Canvas(modifier.size(size)) {
        translate(top = -this.size.height * BOB_AMPLITUDE * bob) {
            drawBody()
            drawFace(mood)
        }
    }
}

private fun DrawScope.drawBody() {
    val w = size.width
    val h = size.height
    val scallop = 0.24f
    val path =
        Path().apply {
            moveTo(w * 0.14f, h * 0.88f)
            lineTo(w * 0.14f, h * 0.42f)
            arcTo(Rect(w * 0.14f, h * 0.06f, w * 0.86f, h * 0.78f), 180f, 180f, false)
            lineTo(w * 0.86f, h * 0.88f)
            repeat(3) { index ->
                val from = 0.86f - scallop * index
                val to = from - scallop
                quadraticTo(w * (from + to) / 2, h * 1.02f, w * to, h * 0.88f)
            }
            close()
        }
    drawPath(path, Brush.verticalGradient(listOf(BodyTop, BodyBottom)))
    drawOval(
        Color.White.copy(alpha = 0.6f),
        Offset(w * 0.24f, h * 0.2f),
        Size(w * 0.1f, h * 0.07f),
    )
}

private fun DrawScope.drawFace(mood: MascotMood) {
    val w = size.width
    val h = size.height
    val eyeY = h * 0.44f
    val left = Offset(w * 0.37f, eyeY)
    val right = Offset(w * 0.63f, eyeY)
    val stroke = Stroke(w * 0.035f, cap = StrokeCap.Round)
    drawCircle(Cheek.copy(alpha = 0.55f), w * 0.05f, Offset(w * 0.26f, h * 0.55f))
    drawCircle(Cheek.copy(alpha = 0.55f), w * 0.05f, Offset(w * 0.74f, h * 0.55f))
    when (mood) {
        MascotMood.SLEEPY -> {
            listOf(left, right).forEach { drawEyeArc(it, w * 0.055f, up = false, stroke) }
            drawOval(Ink, Offset(w * 0.47f, h * 0.55f), Size(w * 0.06f, h * 0.05f))
            drawZ(Offset(w * 0.8f, h * 0.12f), w * 0.07f, stroke)
        }
        MascotMood.CHEER -> {
            listOf(left, right).forEach { drawEyeArc(it, w * 0.06f, up = true, stroke) }
            drawArc(Ink, 0f, 180f, true, Offset(w * 0.43f, h * 0.52f), Size(w * 0.14f, h * 0.1f))
            drawSparkle(Offset(w * 0.92f, h * 0.2f), w * 0.07f)
            drawSparkle(Offset(w * 0.06f, h * 0.36f), w * 0.05f)
        }
        MascotMood.THINKING -> {
            drawEye(left, w, lookUp = true)
            drawEye(right, w, lookUp = true)
            drawCircle(Ink, w * 0.022f, Offset(w * 0.5f, h * 0.57f))
        }
        MascotMood.HAPPY -> {
            drawEye(left, w)
            drawEye(right, w)
            drawArc(
                Ink,
                20f,
                140f,
                false,
                Offset(w * 0.44f, h * 0.51f),
                Size(w * 0.12f, h * 0.08f),
                style = stroke,
            )
        }
    }
}

private fun DrawScope.drawEye(center: Offset, w: Float, lookUp: Boolean = false) {
    val shift = if (lookUp) -w * 0.012f else 0f
    drawOval(
        Ink,
        Offset(center.x - w * 0.04f, center.y - w * 0.06f + shift),
        Size(w * 0.08f, w * 0.12f),
    )
    drawCircle(Color.White, w * 0.017f, Offset(center.x + w * 0.012f, center.y - w * 0.03f + shift))
}

private fun DrawScope.drawEyeArc(center: Offset, radius: Float, up: Boolean, stroke: Stroke) {
    drawArc(
        Ink,
        if (up) 180f else 0f,
        180f,
        false,
        Offset(center.x - radius, center.y - radius / 2),
        Size(radius * 2, radius),
        style = stroke,
    )
}

private fun DrawScope.drawSparkle(center: Offset, radius: Float) {
    val path =
        Path().apply {
            moveTo(center.x, center.y - radius)
            quadraticTo(center.x, center.y, center.x + radius, center.y)
            quadraticTo(center.x, center.y, center.x, center.y + radius)
            quadraticTo(center.x, center.y, center.x - radius, center.y)
            quadraticTo(center.x, center.y, center.x, center.y - radius)
            close()
        }
    drawPath(path, Gold)
}

private fun DrawScope.drawZ(origin: Offset, side: Float, stroke: Stroke) {
    val path =
        Path().apply {
            moveTo(origin.x, origin.y)
            lineTo(origin.x + side, origin.y)
            lineTo(origin.x, origin.y + side)
            lineTo(origin.x + side, origin.y + side)
        }
    drawPath(path, Color(0xFF8B5CF6), style = stroke)
}
