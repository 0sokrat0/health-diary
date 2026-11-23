package com.example.healthdiary.controller.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.healthdiary.app.graph
import com.example.healthdiary.entity.ChatMessage
import com.example.healthdiary.usecase.CoachUseCase
import com.example.healthdiary.usecase.DiaryUseCase
import com.example.healthdiary.usecase.chatSuggestions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val HISTORY_LIMIT = 12
private const val SUGGESTION_DAYS = 7
private const val ERROR_TEXT = "Не получилось связаться с ИИ. Проверьте интернет и повторите."

class ChatViewModel(private val coach: CoachUseCase, diary: DiaryUseCase) : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    private val _thinking = MutableStateFlow(false)

    val suggestions =
        diary
            .observeHistory()
            .map { chatSuggestions(it.take(SUGGESTION_DAYS).reversed()) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    val thinking: StateFlow<Boolean> = _thinking.asStateFlow()

    fun send(text: String) {
        val question = text.trim()
        if (question.isEmpty() || _thinking.value) return
        _messages.update { it + ChatMessage(question, fromUser = true) }
        viewModelScope.launch {
            _thinking.value = true
            val history = _messages.value.filterNot { it.isError }.takeLast(HISTORY_LIMIT)
            val answer = coach.chat(history)
            _messages.update { it + (answer?.let(::reply) ?: errorReply()) }
            _thinking.value = false
        }
    }

    fun markTyped() = _messages.update { list -> list.map { it.copy(animate = false) } }

    private fun reply(text: String) = ChatMessage(text, fromUser = false, animate = true)

    private fun errorReply() = ChatMessage(ERROR_TEXT, fromUser = false, isError = true)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val graph = graph()
                ChatViewModel(graph.coach, graph.diary)
            }
        }
    }
}
