package com.example.healthdiary.core.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.healthdiary.core.data.AiAssistant
import com.example.healthdiary.core.data.AiState

/** Карточка вопроса к встроенной нейросети: ответ появляется плавно. */
@Composable
fun AiCard(title: String, button: String, assistant: AiAssistant) = Section(title) {
    val state by assistant.state.collectAsState()

    AnimatedContent(state, label = "ai") { current ->
        when (current) {
            AiState.Idle -> Text(
                if (assistant.available) "ИИ готовит расшифровку ваших записей." else "ИИ недоступен: приложение собрано без ключа OpenRouter.",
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
    Button(onClick = assistant::ask, enabled = assistant.available && state != AiState.Loading) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, Modifier.size(18.dp))
        Text(button, Modifier.padding(start = 6.dp))
    }
}
