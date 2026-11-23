package com.example.healthdiary.usecase

class DeleteMedicine(private val repository: HealthRepository) {
    suspend operator fun invoke(id: Long) = repository.deleteMedicine(id)
}
