package com.example.healthdiary.presentation.journal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthdiary.domain.model.Day
import com.example.healthdiary.domain.rules.WATER_GOAL_ML
import com.example.healthdiary.presentation.common.AdaptiveGrid
import com.example.healthdiary.presentation.common.MoodFace
import com.example.healthdiary.presentation.common.MoodPicker
import com.example.healthdiary.presentation.common.SleepSlider
import com.example.healthdiary.presentation.common.fullWidthItem
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

private const val MAX_WATER_DIGITS = 5

private fun prettyDate(date: String) =
    LocalDate.parse(date)
        .format(DateTimeFormatter.ofPattern("EE, d MMMM", Locale.forLanguageTag("ru")))
        .replaceFirstChar { it.uppercase() }

@Composable
fun JournalScreen(modifier: Modifier = Modifier, model: JournalViewModel = viewModel()) {
    val history by model.history.collectAsState()
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<Day?>(null) }
    var picking by remember { mutableStateOf(false) }

    AdaptiveGrid(modifier, spacing = 12.dp) {
        fullWidthItem {
            FilledTonalButton(onClick = { picking = true }) {
                Icon(Icons.Filled.EditCalendar, contentDescription = null, Modifier.size(18.dp))
                Text("Добавить день", Modifier.padding(start = 6.dp))
            }
        }
        if (history.isEmpty()) {
            fullWidthItem {
                Text(
                    "Записей пока нет: отметьте день на вкладке «Сегодня» или добавьте прошлый.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(history, key = { it.date }) { day -> DayRow(day) { editing = day } }
    }
    if (picking) {
        DatePickerSheet(
            onPick = { date ->
                picking = false
                scope.launch { editing = model.dayFor(date) }
            },
            onDismiss = { picking = false },
        )
    }
    editing?.let { day ->
        DayEditor(day, onSave = { model.save(it) }, onDismiss = { editing = null })
    }
}

@Composable
private fun DayRow(day: Day, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors =
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(prettyDate(day.date), fontWeight = FontWeight.Bold)
                val sleep = "%.1f".format(day.sleepHours)
                Text(
                    "Вода ${day.waterMl} из $WATER_GOAL_ML мл, сон $sleep ч, " +
                        "шаги ${day.steps}, кофе ${day.coffee}",
                    style = MaterialTheme.typography.bodyMedium,
                    color =
                        if (day.waterMl >= WATER_GOAL_ML) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (day.mood > 0) MoodFace(day.mood, selected = false, Modifier.size(40.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerSheet(onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val today = LocalDate.now()
    val state =
        rememberDatePickerState(
            selectableDates =
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long) =
                        !Instant.ofEpochMilli(utcTimeMillis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                            .isAfter(today)
                }
        )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    state.selectedDateMillis?.let {
                        onPick(
                            Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()
                        )
                    }
                },
                enabled = state.selectedDateMillis != null,
            ) {
                Text("Выбрать")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    ) {
        DatePicker(state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayEditor(day: Day, onSave: (Day) -> Unit, onDismiss: () -> Unit) {
    var water by remember { mutableStateOf(day.waterMl.toString()) }
    var steps by remember { mutableStateOf(day.steps.toString()) }
    var coffee by remember { mutableStateOf(day.coffee.toString()) }
    var sleep by remember { mutableFloatStateOf(day.sleepHours) }
    var mood by remember { mutableIntStateOf(day.mood) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(prettyDate(day.date), style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                water,
                { water = it.filter(Char::isDigit).take(MAX_WATER_DIGITS) },
                Modifier.fillMaxWidth(),
                label = { Text("Вода, мл") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
            OutlinedTextField(
                steps,
                { steps = it.filter(Char::isDigit).take(MAX_WATER_DIGITS) },
                Modifier.fillMaxWidth(),
                label = { Text("Шаги") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
            OutlinedTextField(
                coffee,
                { coffee = it.filter(Char::isDigit).take(2) },
                Modifier.fillMaxWidth(),
                label = { Text("Кофе, чашек") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
            Text("Сон: %.1f ч".format(sleep))
            SleepSlider(sleep) { sleep = it }
            Text("Самочувствие")
            MoodPicker(mood) { mood = it }
            Row(
                Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(onClick = onDismiss, Modifier.weight(1f)) { Text("Отмена") }
                Button(
                    onClick = {
                        onSave(
                            day.copy(
                                waterMl = water.toIntOrNull() ?: 0,
                                sleepHours = sleep,
                                mood = mood,
                                steps = steps.toIntOrNull() ?: 0,
                                coffee = coffee.toIntOrNull() ?: 0,
                            )
                        )
                        onDismiss()
                    },
                    Modifier.weight(1f),
                ) {
                    Text("Сохранить")
                }
            }
        }
    }
}
