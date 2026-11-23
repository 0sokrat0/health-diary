package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.HealthRepository

class DeleteMedicine(private val repository: HealthRepository) {
    suspend operator fun invoke(id: Long) = repository.deleteMedicine(id)
}
