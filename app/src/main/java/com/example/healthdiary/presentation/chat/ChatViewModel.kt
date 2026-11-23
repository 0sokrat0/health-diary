package com.example.healthdiary.presentation.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.AppGraph
import com.example.healthdiary.domain.model.ChatMessage
import com.example.healthdiary.domain.usecase.aiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val HISTORY_LIMIT = 12
private const val ERROR_TEXT = "Не получилось связаться с ИИ. Проверьте интернет и повторите."

class ChatViewModel(app: Application) : AndroidViewModel(app) {
    private val graph = AppGraph.get(app)
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    private val _thinking = MutableStateFlow(false)

    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    val thinking: StateFlow<Boolean> = _thinking.asStateFlow()

    fun send(text: String) {
        val question = text.trim()
        if (question.isEmpty() || _thinking.value) return
        _messages.update { it + ChatMessage(question, fromUser = true) }
        viewModelScope.launch {
            _thinking.value = true
            val history = _messages.value.filterNot { it.isError }.takeLast(HISTORY_LIMIT)
            val answer = aiText { graph.sendChatMessage(history) }
            _messages.update { it + (answer?.let(::reply) ?: errorReply()) }
            _thinking.value = false
        }
    }

    private fun reply(text: String) = ChatMessage(text, fromUser = false)

    private fun errorReply() = ChatMessage(ERROR_TEXT, fromUser = false, isError = true)
}
