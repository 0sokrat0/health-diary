package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.HealthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveLastWeight(private val repository: HealthRepository) {
    operator fun invoke(): Flow<Float> =
        repository.history.map { days -> days.firstOrNull { it.weightKg > 0f }?.weightKg ?: 0f }
}
