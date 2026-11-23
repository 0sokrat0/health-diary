package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.model.Medicine
import com.example.healthdiary.domain.repository.HealthRepository

class AddMedicine(private val repository: HealthRepository) {
    suspend operator fun invoke(name: String, time: String): Medicine =
        repository.addMedicine(name, time)
}
