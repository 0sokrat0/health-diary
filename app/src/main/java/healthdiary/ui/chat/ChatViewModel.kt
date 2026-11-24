package healthdiary.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.container
import healthdiary.data.model.ChatMessage
import healthdiary.domain.usecase.ObserveChatSuggestionsUseCase
import healthdiary.domain.usecase.SendChatMessageUseCase
import healthdiary.ui.common.stateInScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val HISTORY_LIMIT = 12

data class ChatItem(
    val text: String,
    val fromUser: Boolean,
    val isError: Boolean = false,
    val animate: Boolean = false,
)

data class ChatUiState(
    val items: List<ChatItem> = emptyList(),
    val thinking: Boolean = false,
    val suggestions: List<String> = emptyList(),
)

class ChatViewModel(
    private val sendMessage: SendChatMessageUseCase,
    observeSuggestions: ObserveChatSuggestionsUseCase,
) : ViewModel() {
    private val items = MutableStateFlow<List<ChatItem>>(emptyList())
    private val thinking = MutableStateFlow(false)

    val state =
        combine(items, thinking, observeSuggestions(), ::ChatUiState)
            .stateInScreen(viewModelScope, ChatUiState())

    fun send(text: String) {
        val question = text.trim()
        if (question.isEmpty() || thinking.value) return
        items.update { it + ChatItem(question, fromUser = true) }
        viewModelScope.launch {
            thinking.value = true
            val history =
                items.value
                    .filterNot { it.isError }
                    .takeLast(HISTORY_LIMIT)
                    .map { ChatMessage(it.text, it.fromUser) }
            val reply =
                sendMessage(history)
                    .fold(
                        { ChatItem(it, fromUser = false, animate = true) },
                        { ChatItem("", fromUser = false, isError = true) },
                    )
            items.update { it + reply }
            thinking.value = false
        }
    }

    fun markTyped() = items.update { list -> list.map { it.copy(animate = false) } }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = container()
                ChatViewModel(
                    SendChatMessageUseCase(
                        container.diary,
                        container.medicines,
                        container.profile,
                        container.ai,
                    ),
                    ObserveChatSuggestionsUseCase(container.diary),
                )
            }
        }
    }
}
