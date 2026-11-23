package com.example.healthdiary.domain.model

data class ChatMessage(
    val text: String,
    val fromUser: Boolean,
    val isError: Boolean = false,
)
