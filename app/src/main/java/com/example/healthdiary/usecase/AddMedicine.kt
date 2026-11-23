package com.example.healthdiary.usecase

import com.example.healthdiary.entity.Medicine

class AddMedicine(private val repository: HealthRepository) {
    suspend operator fun invoke(name: String, time: String): Medicine =
        repository.addMedicine(name, time)
}
