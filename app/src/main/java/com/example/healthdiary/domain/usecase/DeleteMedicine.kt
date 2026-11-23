package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.repository.HealthRepository

class DeleteMedicine(private val repository: HealthRepository) {
    suspend operator fun invoke(id: Long) = repository.deleteMedicine(id)
}
