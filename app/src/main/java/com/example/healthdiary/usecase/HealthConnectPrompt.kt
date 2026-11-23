package com.example.healthdiary.usecase

class HealthConnectPrompt(private val repository: HealthRepository) {
    fun shouldAsk(): Boolean = repository.shouldAskHealthConnect()

    fun markAsked() = repository.markHealthConnectAsked()
}
