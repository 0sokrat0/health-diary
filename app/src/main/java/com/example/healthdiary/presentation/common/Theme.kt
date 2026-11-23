package com.example.healthdiary.presentation.common

import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColors =
    lightColorScheme(
        primary = Color(0xFF0F766E),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFCCF5EE),
        onPrimaryContainer = Color(0xFF00403A),
        secondary = Color(0xFF4A6368),
        tertiary = Color(0xFF6D28D9),
        background = Color(0xFFF4FAFA),
        onBackground = Color(0xFF0E1A1F),
        surface = Color(0xFFF4FAFA),
        onSurface = Color(0xFF0E1A1F),
        surfaceVariant = Color(0xFFD7E6E8),
        onSurfaceVariant = Color(0xFF475B63),
        surfaceContainerLow = Color(0xFFE8F3F3),
        surfaceContainer = Color(0xFFE0ECED),
        surfaceContainerHigh = Color(0xFFD8E5E7),
        outline = Color(0xFF70858D),
        outlineVariant = Color(0xFFC3D4D8),
    )

private val DarkColors =
    darkColorScheme(
        primary = Color(0xFF5EEAD4),
        onPrimary = Color(0xFF00382F),
        primaryContainer = Color(0xFF0F4F47),
        onPrimaryContainer = Color(0xFFB9F6EC),
        secondary = Color(0xFF9DB7C0),
        tertiary = Color(0xFFC4B5FD),
        background = Color(0xFF0A1519),
        onBackground = Color(0xFFE3EEF0),
        surface = Color(0xFF0A1519),
        onSurface = Color(0xFFE3EEF0),
        surfaceVariant = Color(0xFF26373E),
        onSurfaceVariant = Color(0xFF9FB4BB),
        surfaceContainerLow = Color(0xFF111E24),
        surfaceContainer = Color(0xFF16252C),
        surfaceContainerHigh = Color(0xFF1C2D35),
        outline = Color(0xFF5B7680),
        outlineVariant = Color(0xFF2B4048),
    )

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
    MetricColors(Color(0xFF0369A1), Color(0xFF6D28D9), Color(0xFF15803D), Color(0xFFB45309))
private val DarkMetrics =
    MetricColors(Color(0xFF7DD3FC), Color(0xFFC4B5FD), Color(0xFF86EFAC), Color(0xFFFCD34D))

val LocalMetricColors = staticCompositionLocalOf { LightMetrics }

@Composable
fun animationsEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
}

@Composable
fun HealthTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalMetricColors provides if (dark) DarkMetrics else LightMetrics) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            shapes = HealthShapes,
            content = content,
        )
    }
}
