package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.repository.HealthRepository

class CollectHealthData(private val repository: HealthRepository) {
    suspend operator fun invoke() = repository.collectHealth()
}
