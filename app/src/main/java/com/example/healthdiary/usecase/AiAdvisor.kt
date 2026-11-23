package com.example.healthdiary.usecase

import com.example.healthdiary.entity.ChatMessage

interface AiAdvisor {
    suspend fun ask(prompt: String): String

    suspend fun chat(context: String, history: List<ChatMessage>): String
}
