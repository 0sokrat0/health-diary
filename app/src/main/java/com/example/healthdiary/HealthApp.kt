package com.example.healthdiary

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import com.example.healthdiary.presentation.common.BarChart
import com.example.healthdiary.presentation.journal.JournalScreen
import com.example.healthdiary.presentation.medicines.MedicinesScreen
import com.example.healthdiary.presentation.stats.StatsScreen
import com.example.healthdiary.presentation.today.TodayScreen

private enum class Tab(val title: String, val icon: ImageVector) {
    Today("Сегодня", Icons.Filled.WaterDrop),
    Medicines("Лекарства", Icons.Filled.Medication),
    Journal("Журнал", Icons.Filled.History),
    Stats("Статистика", Icons.Filled.BarChart),
}

private const val WIDE_SCREEN_DP = 600

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthApp() {
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    val wide = LocalConfiguration.current.screenWidthDp >= WIDE_SCREEN_DP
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
                NavigationBar {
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
        Row(Modifier.padding(padding)) {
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
            Crossfade(tab, Modifier.weight(1f), label = "tab") { current ->
                when (current) {
                    Tab.Today -> TodayScreen()
                    Tab.Medicines -> MedicinesScreen()
                    Tab.Journal -> JournalScreen()
                    Tab.Stats -> StatsScreen()
                }
            }
        }
    }
}
