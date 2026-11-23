package com.example.healthdiary.presentation.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthdiary.domain.model.ChatMessage
import com.example.healthdiary.presentation.common.LocalBottomInset
import com.example.healthdiary.presentation.common.Section

private val SUGGESTIONS =
    listOf(
        "Как улучшить сон?",
        "Хватает ли мне воды?",
        "Почему низкое самочувствие?",
        "Что сделать сегодня вечером?",
    )
private val BUBBLE_MAX_WIDTH = 300.dp
private val BUBBLE_CORNER = 20.dp
private val BUBBLE_TAIL_CORNER = 4.dp

@Composable
fun ChatScreen(modifier: Modifier = Modifier, model: ChatViewModel = viewModel()) {
    val messages by model.messages.collectAsState()
    val thinking by model.thinking.collectAsState()
    val listState = rememberLazyListState()
    val itemCount = messages.size + if (thinking) 1 else 0

    LaunchedEffect(itemCount) {
        if (itemCount > 0) listState.animateScrollToItem(itemCount - 1)
    }

    Column(modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (messages.isEmpty()) item { Intro(onPick = model::send) }
            items(messages) { Bubble(it) }
            if (thinking) item { Bubble(ChatMessage("Думаю...", fromUser = false)) }
        }
        MessageInput(enabled = !thinking, onSend = model::send)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Intro(onPick: (String) -> Unit) {
    Section("ИИ-коуч") {
        Text("Спросите про сон, воду, шаги или самочувствие. Отвечаю по вашим записям за неделю.")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SUGGESTIONS.forEach { question ->
                AssistChip(onClick = { onPick(question) }, label = { Text(question) })
            }
        }
        Text(
            "Это не медицинский совет.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Bubble(message: ChatMessage) {
    val colors = MaterialTheme.colorScheme
    val background =
        when {
            message.isError -> colors.errorContainer
            message.fromUser -> colors.primaryContainer
            else -> colors.surfaceContainerHigh
        }
    val shape =
        if (message.fromUser) {
            RoundedCornerShape(BUBBLE_CORNER, BUBBLE_CORNER, BUBBLE_TAIL_CORNER, BUBBLE_CORNER)
        } else {
            RoundedCornerShape(BUBBLE_CORNER, BUBBLE_CORNER, BUBBLE_CORNER, BUBBLE_TAIL_CORNER)
        }
    Box(Modifier.fillMaxWidth(), contentAlignment = alignmentOf(message)) {
        Surface(
            color = background,
            shape = shape,
            modifier = Modifier.widthIn(max = BUBBLE_MAX_WIDTH),
        ) {
            Text(message.text, Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
        }
    }
}

private fun alignmentOf(message: ChatMessage) =
    if (message.fromUser) Alignment.CenterEnd else Alignment.CenterStart

@Composable
private fun MessageInput(enabled: Boolean, onSend: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val keyboardHeight = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val bottomPadding = maxOf(LocalBottomInset.current, keyboardHeight)
    val send = {
        onSend(text)
        text = ""
    }
    Row(
        Modifier.fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        OutlinedTextField(
            text,
            { text = it },
            Modifier.weight(1f),
            placeholder = { Text("Спросите про здоровье") },
            shape = RoundedCornerShape(28.dp),
            maxLines = 4,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { send() }),
        )
        FilledIconButton(onClick = send, enabled = enabled && text.isNotBlank()) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Отправить")
        }
    }
}
