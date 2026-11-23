package com.example.healthdiary.domain.repository

interface AiAdvisor {
    suspend fun ask(prompt: String): String
}
