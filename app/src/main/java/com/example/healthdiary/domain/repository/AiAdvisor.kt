package com.example.healthdiary.domain.repository

import com.example.healthdiary.domain.model.ChatMessage

interface AiAdvisor {
    suspend fun ask(prompt: String): String

    suspend fun chat(context: String, history: List<ChatMessage>): String
}
