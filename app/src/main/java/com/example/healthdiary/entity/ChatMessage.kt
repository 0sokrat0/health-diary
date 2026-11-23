package com.example.healthdiary.entity

data class ChatMessage(
    val text: String,
    val fromUser: Boolean,
    val isError: Boolean = false,
    val animate: Boolean = false,
)
