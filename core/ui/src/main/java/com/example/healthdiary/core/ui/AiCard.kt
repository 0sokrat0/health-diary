package com.example.healthdiary.core.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.healthdiary.core.data.AiAssistant
import com.example.healthdiary.core.data.AiState

/** Карточка вопроса к нейросети: ответ появляется плавно, ключ OpenRouter вводится в диалоге. */
@Composable
fun AiCard(title: String, button: String, assistant: AiAssistant) = Section(title) {
    val state by assistant.state.collectAsState()
    val hasKey by assistant.hasKey.collectAsState()
    var keyDialog by remember { mutableStateOf(false) }

    AnimatedContent(state, label = "ai") { current ->
        when (current) {
            AiState.Idle -> Text(
                if (hasKey) "Нажмите кнопку: ИИ разберёт ваши записи." else "Для ИИ нужен ключ OpenRouter, указать его можно кнопкой ниже.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AiState.Loading -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp)
                Text("Думаю…")
            }
            is AiState.Done -> Text(current.text)
            is AiState.Failed -> Text(current.message, color = MaterialTheme.colorScheme.error)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Button(onClick = assistant::ask, enabled = hasKey && state != AiState.Loading) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, Modifier.size(18.dp))
            Text(button, Modifier.padding(start = 6.dp))
        }
        TextButton(onClick = { keyDialog = true }) {
            Icon(Icons.Filled.Key, contentDescription = null, Modifier.size(18.dp))
            Text(if (hasKey) "Ключ" else "Указать ключ", Modifier.padding(start = 6.dp))
        }
    }
    if (keyDialog) ApiKeyDialog(onSave = { assistant.saveKey(it) }, onDismiss = { keyDialog = false })
}

@Composable
private fun ApiKeyDialog(onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var key by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ключ OpenRouter") },
        text = {
            OutlinedTextField(
                key, { key = it }, singleLine = true, label = { Text("sk-or-...") }, visualTransformation = PasswordVisualTransformation(),
                supportingText = { Text("Хранится только на этом телефоне. Данные дня уходят в OpenRouter при запросе.") },
            )
        },
        confirmButton = { TextButton(onClick = { onSave(key); onDismiss() }, enabled = key.isNotBlank()) { Text("Сохранить") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}
