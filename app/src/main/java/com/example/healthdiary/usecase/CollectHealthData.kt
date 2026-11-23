package com.example.healthdiary.usecase

class CollectHealthData(private val repository: HealthRepository) {
    suspend operator fun invoke() = repository.collectHealth()
}
