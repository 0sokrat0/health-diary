package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.HealthRepository

class CollectHealthData(private val repository: HealthRepository) {
    suspend operator fun invoke() = repository.collectHealth()
}
