package healthdiary.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import healthdiary.data.model.ThemeMode
import healthdiary.domain.with
import healthdiary.ui.chat.ChatScreen
import healthdiary.ui.common.BarChart
import healthdiary.ui.common.LocalBottomInset
import healthdiary.ui.common.backdropBrush
import healthdiary.ui.journal.JournalScreen
import healthdiary.ui.medicines.MedicinesScreen
import healthdiary.ui.stats.StatsScreen
import healthdiary.ui.today.TodayScreen

private enum class Tab(val title: String, val icon: ImageVector) {
    Today("Сегодня", Icons.Filled.WaterDrop),
    Medicines("Лекарства", Icons.Filled.Medication),
    Journal("Журнал", Icons.Filled.History),
    Stats("Статистика", Icons.Filled.BarChart),
    Chat("ИИ-коуч", Icons.Filled.AutoAwesome),
}

private val WIDE_SCREEN = 600.dp
private const val GLASS_TINT_ALPHA = 0.72f
private val GLASS_BLUR = 24.dp
private val ISLAND_MARGIN = 10.dp
private val IslandShape = RoundedCornerShape(32.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthApp(themeMode: ThemeMode, onThemeChange: (ThemeMode) -> Unit) {
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    val windowWidth =
        with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val wide = windowWidth >= WIDE_SCREEN
    val hazeState = remember { HazeState() }
    val surface = MaterialTheme.colorScheme.surfaceContainerLow
    val glass =
        HazeStyle(
            backgroundColor = surface,
            tint = HazeTint(surface.copy(alpha = GLASS_TINT_ALPHA)),
            blurRadius = GLASS_BLUR,
        )
    Box(Modifier.fillMaxSize().background(backdropBrush())) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                if (tab == Tab.Today) {
                    Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                } else {
                    TopAppBar(
                        title = { Text(tab.title) },
                        colors =
                            TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent,
                                scrolledContainerColor = Color.Transparent,
                            ),
                    )
                }
            },
            bottomBar = {
                if (!wide) {
                    NavigationBar(
                        Modifier.navigationBarsPadding()
                            .padding(horizontal = ISLAND_MARGIN, vertical = ISLAND_MARGIN)
                            .clip(IslandShape)
                            .hazeChild(hazeState, glass)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, IslandShape),
                        containerColor = Color.Transparent,
                        windowInsets = WindowInsets(0),
                    ) {
                        Tab.entries.forEach {
                            NavigationBarItem(
                                selected = tab == it,
                                onClick = { tab = it },
                                icon = { Icon(it.icon, contentDescription = null) },
                                label = {
                                    Text(
                                        it.title,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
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
                CompositionLocalProvider(
                    LocalBottomInset provides padding.calculateBottomPadding()
                ) {
                    Crossfade(tab, Modifier.weight(1f).haze(hazeState), label = "tab") { current ->
                        when (current) {
                            Tab.Today ->
                                TodayScreen(themeMode = themeMode, onThemeChange = onThemeChange)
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
}
