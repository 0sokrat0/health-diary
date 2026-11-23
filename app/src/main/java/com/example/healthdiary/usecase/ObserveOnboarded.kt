package com.example.healthdiary.usecase

import kotlinx.coroutines.flow.StateFlow

class ObserveOnboarded(private val repository: HealthRepository) {
    operator fun invoke(): StateFlow<Boolean> = repository.onboarded
}
