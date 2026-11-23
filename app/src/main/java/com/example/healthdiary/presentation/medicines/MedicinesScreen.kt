package com.example.healthdiary.presentation.medicines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MedicinesScreen(modifier: Modifier = Modifier, model: MedicinesViewModel = viewModel()) {
    val rows by model.rows.collectAsState()
    var adding by remember { mutableStateOf(false) }
    LazyColumn(
        modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            FilledTonalButton(onClick = { adding = true }) {
                Icon(Icons.Filled.Add, contentDescription = null, Modifier.size(18.dp))
                Text("Добавить лекарство", Modifier.padding(start = 6.dp))
            }
        }
        if (rows.isEmpty()) {
            item {
                Text(
                    "Добавьте лекарство или витамин: в назначенное время " +
                        "придёт напоминание с кнопкой «Принял».",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else
            item {
                Text(
                    "Принято сегодня: ${rows.count { it.taken }} из ${rows.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        items(rows, key = { it.medicine.id }) { row ->
            Card(
                Modifier.fillMaxWidth(),
                colors =
                    CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
            ) {
                Row(
                    Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        row.taken,
                        { model.setTaken(row.medicine, it) },
                        Modifier.semantics { contentDescription = "Принял ${row.medicine.name}" },
                    )
                    Text(row.medicine.name, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text(row.medicine.time, style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { model.delete(row.medicine) }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Удалить ${row.medicine.name}",
                        )
                    }
                }
            }
        }
    }
    if (adding) AddDialog(onAdd = model::add, onDismiss = { adding = false })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddDialog(onAdd: (String, String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    val time = rememberTimePickerState(initialHour = 9, initialMinute = 0, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новое лекарство") },
        text = {
            androidx.compose.foundation.layout.Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    name,
                    { name = it.take(MAX_NAME) },
                    label = { Text("Название") },
                    singleLine = true,
                )
                TimePicker(time)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(name, "%02d:%02d".format(time.hour, time.minute))
                    onDismiss()
                },
                enabled = name.isNotBlank(),
            ) {
                Text("Добавить")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

private const val MAX_NAME = 40
