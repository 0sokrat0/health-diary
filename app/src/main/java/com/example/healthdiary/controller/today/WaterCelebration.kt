package com.example.healthdiary.controller.today

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.healthdiary.entity.WATER_GOAL_ML
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.delay
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter

private const val CONFETTI_DURATION_MS = 3000L
private const val NOT_SET = -1

private val CONFETTI =
    listOf(
        Party(
            speed = 0f,
            maxSpeed = 30f,
            damping = 0.9f,
            spread = 360,
            colors = listOf(0x7DD3FC, 0x5EEAD4, 0xC4B5FD, 0x86EFAC, 0xFCD34D),
            emitter = Emitter(duration = 120, TimeUnit.MILLISECONDS).max(120),
            position = Position.Relative(0.5, 0.25),
        )
    )

@Composable
fun WaterCelebration(waterMl: Int) {
    var visible by remember { mutableStateOf(false) }
    var previousMl by remember { mutableIntStateOf(NOT_SET) }
    LaunchedEffect(waterMl) {
        if (previousMl != NOT_SET && previousMl < WATER_GOAL_ML && waterMl >= WATER_GOAL_ML) {
            visible = true
            delay(CONFETTI_DURATION_MS)
            visible = false
        }
        previousMl = waterMl
    }
    if (visible) KonfettiView(Modifier.fillMaxSize(), parties = CONFETTI)
}
