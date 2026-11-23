package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.HealthRepository

class HealthConnectPrompt(private val repository: HealthRepository) {
    fun shouldAsk(): Boolean = repository.shouldAskHealthConnect()

    fun markAsked() = repository.markHealthConnectAsked()
}
