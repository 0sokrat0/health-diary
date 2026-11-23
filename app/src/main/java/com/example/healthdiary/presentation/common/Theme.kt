package com.example.healthdiary.presentation.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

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
    CompositionLocalProvider(LocalMetricColors provides if (dark) DarkMetrics else LightMetrics) {
        MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
    }
}
