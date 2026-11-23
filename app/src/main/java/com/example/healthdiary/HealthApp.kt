package com.example.healthdiary

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.example.healthdiary.presentation.chat.ChatScreen
import com.example.healthdiary.presentation.common.BarChart
import com.example.healthdiary.presentation.common.LocalBottomInset
import com.example.healthdiary.presentation.journal.JournalScreen
import com.example.healthdiary.presentation.medicines.MedicinesScreen
import com.example.healthdiary.presentation.stats.StatsScreen
import com.example.healthdiary.presentation.today.TodayScreen
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild

private enum class Tab(val title: String, val icon: ImageVector) {
    Today("Сегодня", Icons.Filled.WaterDrop),
    Medicines("Лекарства", Icons.Filled.Medication),
    Journal("Журнал", Icons.Filled.History),
    Stats("Статистика", Icons.Filled.BarChart),
    Chat("ИИ-коуч", Icons.Filled.AutoAwesome),
}

private const val WIDE_SCREEN_DP = 600
private const val GLASS_TINT_ALPHA = 0.72f
private val GLASS_BLUR = 24.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthApp() {
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    val wide = LocalConfiguration.current.screenWidthDp >= WIDE_SCREEN_DP
    val hazeState = remember { HazeState() }
    val surface = MaterialTheme.colorScheme.surface
    val glass =
        HazeStyle(
            backgroundColor = surface,
            tint = HazeTint(surface.copy(alpha = GLASS_TINT_ALPHA)),
            blurRadius = GLASS_BLUR,
        )
    Scaffold(
        topBar = {
            if (tab == Tab.Today) {
                Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            } else {
                TopAppBar(title = { Text(tab.title) })
            }
        },
        bottomBar = {
            if (!wide) {
                NavigationBar(
                    Modifier.hazeChild(hazeState, glass),
                    containerColor = Color.Transparent,
                ) {
                    Tab.entries.forEach {
                        NavigationBarItem(
                            selected = tab == it,
                            onClick = { tab = it },
                            icon = { Icon(it.icon, contentDescription = null) },
                            label = { Text(it.title) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        val layout = LocalLayoutDirection.current
        val sides =
            Modifier.padding(
                start = padding.calculateStartPadding(layout),
                top = padding.calculateTopPadding(),
                end = padding.calculateEndPadding(layout),
            )
        Row(sides) {
            if (wide) {
                NavigationRail {
                    Tab.entries.forEach {
                        NavigationRailItem(
                            selected = tab == it,
                            onClick = { tab = it },
                            icon = { Icon(it.icon, contentDescription = null) },
                            label = { Text(it.title) },
                        )
                    }
                }
            }
            CompositionLocalProvider(LocalBottomInset provides padding.calculateBottomPadding()) {
                Crossfade(tab, Modifier.weight(1f).haze(hazeState), label = "tab") { current ->
                    when (current) {
                        Tab.Today -> TodayScreen()
                        Tab.Medicines -> MedicinesScreen()
                        Tab.Journal -> JournalScreen()
                        Tab.Stats -> StatsScreen()
                        Tab.Chat -> ChatScreen()
                    }
                }
            }
        }
    }
}
