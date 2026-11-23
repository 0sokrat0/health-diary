package com.example.healthdiary.presentation.common

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors =
    lightColorScheme(primary = Color(0xFF0369A1), tertiary = Color(0xFF6D28D9))
private val DarkColors = darkColorScheme(primary = Color(0xFF7DD3FC), tertiary = Color(0xFFC4B5FD))

class MetricColors(val water: Color, val sleep: Color, val steps: Color, val coffee: Color)

private val LightMetrics =
    MetricColors(Color(0xFF0369A1), Color(0xFF6D28D9), Color(0xFF15803D), Color(0xFFB45309))
private val DarkMetrics =
    MetricColors(Color(0xFF7DD3FC), Color(0xFFC4B5FD), Color(0xFF86EFAC), Color(0xFFFCD34D))

val LocalMetricColors = staticCompositionLocalOf { LightMetrics }

@Composable
fun HealthTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val colorScheme =
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            dark -> DarkColors
            else -> LightColors
        }
    CompositionLocalProvider(LocalMetricColors provides if (dark) DarkMetrics else LightMetrics) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
