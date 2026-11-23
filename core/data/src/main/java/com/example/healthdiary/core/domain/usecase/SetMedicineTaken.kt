package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.HealthRepository

class SetMedicineTaken(private val repository: HealthRepository) {
    suspend operator fun invoke(id: Long, taken: Boolean) = repository.setTaken(id, taken)
}
