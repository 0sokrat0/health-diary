package healthdiary.ui.chat

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import healthdiary.ui.common.LocalBottomInset
import healthdiary.ui.common.Mascot
import healthdiary.ui.common.MascotMood
import healthdiary.ui.common.markdown
import kotlinx.coroutines.delay

private val BUBBLE_MAX_WIDTH = 300.dp
private val BUBBLE_CORNER = 20.dp
private val BUBBLE_TAIL_CORNER = 4.dp
private const val ERROR_TEXT = "Не получилось связаться с ИИ. Проверьте интернет и повторите."
private const val TYPING_STEP = 3
private const val TYPING_DELAY_MS = 16L

@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    model: ChatViewModel = viewModel(factory = ChatViewModel.Factory),
) {
    val state by model.state.collectAsStateWithLifecycle()
    val messages = state.items
    val thinking = state.thinking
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
            if (messages.isEmpty()) item { Intro(state.suggestions, onPick = model::send) }
            items(messages) { Bubble(it, onTyped = model::markTyped) }
            if (thinking) item { Bubble(ChatItem("Думаю...", fromUser = false), thinking = true) }
        }
        MessageInput(enabled = !thinking, onSend = model::send)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Intro(suggestions: List<String>, onPick: (String) -> Unit) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Mascot(mood = MascotMood.CHEER, size = 120.dp)
        Text("Привет, я Люми", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Спросите про сон, воду или самочувствие, отвечу по вашим записям за неделю.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
            suggestions.forEach { question ->
                AssistChip(onClick = { onPick(question) }, label = { Text(question) })
            }
        }
    }
}

@Composable
private fun Bubble(item: ChatItem, thinking: Boolean = false, onTyped: () -> Unit = {}) {
    val message = if (item.isError) item.copy(text = ERROR_TEXT) else item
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
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top,
    ) {
        if (!message.fromUser) {
            Mascot(
                mood = if (thinking) MascotMood.THINKING else MascotMood.HAPPY,
                size = 36.dp,
                modifier = Modifier.padding(end = 8.dp),
            )
        }
        Surface(
            color = background,
            shape = shape,
            modifier = Modifier.widthIn(max = BUBBLE_MAX_WIDTH),
        ) {
            val visible = typedPrefix(message, onTyped)
            Text(markdown(visible), Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
        }
    }
}

@Composable
private fun typedPrefix(message: ChatItem, onTyped: () -> Unit): String {
    var length by remember { mutableIntStateOf(if (message.animate) 0 else message.text.length) }
    LaunchedEffect(message.animate) {
        if (!message.animate) return@LaunchedEffect
        while (length < message.text.length) {
            length = minOf(length + TYPING_STEP, message.text.length)
            delay(TYPING_DELAY_MS)
        }
        onTyped()
    }
    return message.text.take(length)
}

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
        verticalAlignment = Alignment.Top,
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
