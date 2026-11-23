package com.example.healthdiary.usecase

class SetMedicineTaken(private val repository: HealthRepository) {
    suspend operator fun invoke(id: Long, taken: Boolean) = repository.setTaken(id, taken)
}
