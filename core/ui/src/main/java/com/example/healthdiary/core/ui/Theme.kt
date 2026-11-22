package com.example.healthdiary.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Стандартная схема Material 3 с одним акцентом: вода, голубой с контрастом 5.9:1 к белому тексту кнопок
private val LightColors = lightColorScheme(primary = Color(0xFF0369A1), tertiary = Color(0xFF6D28D9))
private val DarkColors = darkColorScheme(primary = Color(0xFF7DD3FC), tertiary = Color(0xFFC4B5FD))

@Composable
fun HealthTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
