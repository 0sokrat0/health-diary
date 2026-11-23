package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.repository.HealthRepository

class HealthConnectPrompt(private val repository: HealthRepository) {
    fun shouldAsk(): Boolean = repository.shouldAskHealthConnect()

    fun markAsked() = repository.markHealthConnectAsked()
}
