package com.example.healthdiary.usecase

import kotlinx.coroutines.flow.StateFlow

class ObserveHeight(private val repository: HealthRepository) {
    operator fun invoke(): StateFlow<Int> = repository.heightCm
}
