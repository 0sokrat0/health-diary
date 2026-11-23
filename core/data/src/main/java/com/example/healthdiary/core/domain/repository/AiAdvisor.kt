package com.example.healthdiary.core.domain.repository

interface AiAdvisor {
    suspend fun ask(prompt: String): String
}
