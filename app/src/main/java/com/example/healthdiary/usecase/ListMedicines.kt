package com.example.healthdiary.usecase

import com.example.healthdiary.entity.Medicine

class ListMedicines(private val repository: HealthRepository) {
    suspend operator fun invoke(): List<Medicine> = repository.allMedicines()
}
