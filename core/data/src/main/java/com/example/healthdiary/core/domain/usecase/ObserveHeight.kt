package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.HealthRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveHeight(private val repository: HealthRepository) {
    operator fun invoke(): StateFlow<Int> = repository.heightCm
}
