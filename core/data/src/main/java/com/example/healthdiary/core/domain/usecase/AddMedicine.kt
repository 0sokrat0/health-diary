package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.model.Medicine
import com.example.healthdiary.core.domain.repository.HealthRepository

class AddMedicine(private val repository: HealthRepository) {
    suspend operator fun invoke(name: String, time: String): Medicine =
        repository.addMedicine(name, time)
}
