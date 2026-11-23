package com.example.healthdiary.presentation.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.healthdiary.domain.model.Day
import com.example.healthdiary.domain.rules.SYMPTOM_TAGS
import com.example.healthdiary.domain.rules.bmi
import com.example.healthdiary.domain.rules.bmiCategory
import com.example.healthdiary.domain.rules.normalWeightRange
import com.example.healthdiary.domain.rules.symptomList
import com.example.healthdiary.presentation.common.CollapsibleSection
import com.example.healthdiary.presentation.common.Section
import kotlinx.coroutines.delay

private const val WEIGHT_STEP_KG = 0.5f
private const val START_WEIGHT_KG = 70f
private const val BMI_SCALE_MIN = 15f
private const val BMI_SCALE_MAX = 40f
private const val MIN_HEIGHT_CM = 100
private const val MAX_HEIGHT_CM = 250
private const val MAX_NOTE = 300
private const val NOTE_SAVE_DELAY_MS = 600L

@Composable
internal fun WeightCard(weightKg: Float, model: TodayViewModel) {
    Section("Вес и ИМТ") {
        val lastWeight by model.lastWeightKg.collectAsState()
        val heightCm by model.heightCm.collectAsState()
        var heightDialog by remember { mutableStateOf(false) }
        val weight = if (weightKg > 0f) weightKg else lastWeight
        val index = bmi(weight, heightCm)
        val base = if (weight > 0f) weight else START_WEIGHT_KG
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (weight > 0f) "%.1f кг".format(weight) else "вес не отмечен",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    if (weightKg > 0f || weight == 0f) "сегодня" else "последняя запись",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FilledTonalIconButton(
                onClick = { model.setWeight(base - WEIGHT_STEP_KG) },
                modifier = Modifier.semantics { contentDescription = "Уменьшить вес" },
            ) {
                Icon(Icons.Filled.Remove, contentDescription = null)
            }
            FilledTonalIconButton(
                onClick = { model.setWeight(base + WEIGHT_STEP_KG) },
                modifier = Modifier.semantics { contentDescription = "Увеличить вес" },
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
            }
        }
        when {
            heightCm == 0 ->
                Text("Укажите рост, чтобы увидеть ИМТ", style = MaterialTheme.typography.bodyMedium)
            index == 0f ->
                Text("Отметьте вес, чтобы увидеть ИМТ", style = MaterialTheme.typography.bodyMedium)
            else -> {
                Text(
                    "ИМТ %.1f: ${bmiCategory(index)}".format(index),
                    style = MaterialTheme.typography.titleMedium,
                )
                LinearProgressIndicator(
                    progress = {
                        ((index - BMI_SCALE_MIN) / (BMI_SCALE_MAX - BMI_SCALE_MIN)).coerceIn(0f, 1f)
                    },
                    Modifier.fillMaxWidth(),
                )
                val normal = normalWeightRange(heightCm)
                Text(
                    "Норма для роста $heightCm см: %.0f-%.0f кг"
                        .format(normal.start, normal.endInclusive),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        TextButton(onClick = { heightDialog = true }) {
            Text(if (heightCm > 0) "Рост: $heightCm см" else "Указать рост")
        }
        if (heightDialog) {
            HeightDialog(heightCm, onSave = model::saveHeight, onDismiss = { heightDialog = false })
        }
    }
}

@Composable
private fun HeightDialog(current: Int, onSave: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(if (current > 0) "$current" else "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Рост, см") },
        text = {
            OutlinedTextField(
                text,
                { text = it.filter(Char::isDigit).take(3) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(text.toIntOrNull() ?: 0)
                    onDismiss()
                },
                enabled = text.toIntOrNull() in MIN_HEIGHT_CM..MAX_HEIGHT_CM,
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SymptomsCard(day: Day, model: TodayViewModel) {
    CollapsibleSection("Симптомы и заметка") {
        val selected = day.symptomList()
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SYMPTOM_TAGS.forEach { tag ->
                FilterChip(
                    selected = tag in selected,
                    onClick = { model.toggleSymptom(tag) },
                    label = { Text(tag) },
                )
            }
        }
        var note by remember(day.date) { mutableStateOf(day.note) }
        LaunchedEffect(note) {
            delay(NOTE_SAVE_DELAY_MS)
            if (note != day.note) model.setNote(note)
        }
        OutlinedTextField(
            note,
            { note = it.take(MAX_NOTE) },
            Modifier.fillMaxWidth(),
            label = { Text("Заметка к дню") },
            minLines = 2,
        )
    }
}
