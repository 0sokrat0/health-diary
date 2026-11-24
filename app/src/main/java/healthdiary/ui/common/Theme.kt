package healthdiary.ui.common

import android.app.Activity
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import healthdiary.data.model.ThemeMode

private val LightColors =
    lightColorScheme(
        primary = Color(0xFF5B3FD9),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE5DDFF),
        onPrimaryContainer = Color(0xFF21005D),
        secondary = Color(0xFF625B80),
        tertiary = Color(0xFF0F766E),
        background = Color(0xFFF7F3FF),
        onBackground = Color(0xFF1B1530),
        surface = Color(0xFFF7F3FF),
        onSurface = Color(0xFF1B1530),
        surfaceVariant = Color(0xFFE6DFF7),
        onSurfaceVariant = Color(0xFF5A5275),
        surfaceContainerLow = Color(0xFFEEE8FB),
        surfaceContainer = Color(0xFFE7E0F7),
        surfaceContainerHigh = Color(0xFFE0D8F4),
        outline = Color(0xFF7B7494),
        outlineVariant = Color(0xFFD5CCEE),
    )

private val DarkColors =
    darkColorScheme(
        primary = Color(0xFFB8A4FF),
        onPrimary = Color(0xFF1E0A5C),
        primaryContainer = Color(0xFF3A2A8F),
        onPrimaryContainer = Color(0xFFE6DEFF),
        secondary = Color(0xFFC9BFEA),
        tertiary = Color(0xFF7DE3D0),
        background = Color(0xFF0F0B26),
        onBackground = Color(0xFFEAE4FF),
        surface = Color(0xFF0F0B26),
        onSurface = Color(0xFFEAE4FF),
        surfaceVariant = Color(0xFF2E2662),
        onSurfaceVariant = Color(0xFFB9B0DD),
        surfaceContainerLow = Color(0xFF1C1646),
        surfaceContainer = Color(0xFF231C55),
        surfaceContainerHigh = Color(0xFF2A2260),
        outline = Color(0xFF7B71AD),
        outlineVariant = Color(0xFF3A3270),
    )

private val LightBackdrop = listOf(Color(0xFFEADFFF), Color(0xFFF7F3FF), Color(0xFFE3D8FF))
private val DarkBackdrop = listOf(Color(0xFF2A1A6B), Color(0xFF130C33), Color(0xFF1F1252))

@Composable
fun backdropBrush(): Brush =
    Brush.verticalGradient(if (LocalDarkTheme.current) DarkBackdrop else LightBackdrop)

private val HealthShapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(14.dp),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(36.dp),
    )

class MetricColors(val water: Color, val sleep: Color, val steps: Color, val coffee: Color)

private val LightMetrics =
    MetricColors(Color(0xFF0369A1), Color(0xFFA21CAF), Color(0xFF15803D), Color(0xFFB45309))
private val DarkMetrics =
    MetricColors(Color(0xFF7DD3FC), Color(0xFFF0ABFC), Color(0xFF86EFAC), Color(0xFFFCD34D))

val LocalMetricColors = staticCompositionLocalOf { LightMetrics }

val LocalDarkTheme = staticCompositionLocalOf { true }

@Composable
fun animationsEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
}

@Composable
fun HealthTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark =
        when (mode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
    val view = LocalView.current
    SideEffect {
        val window = (view.context as Activity).window
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !dark
        controller.isAppearanceLightNavigationBars = !dark
    }
    CompositionLocalProvider(
        LocalMetricColors provides if (dark) DarkMetrics else LightMetrics,
        LocalDarkTheme provides dark,
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            shapes = HealthShapes,
            typography = HealthTypography,
            content = content,
        )
    }
}
