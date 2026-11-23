package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.model.Medicine
import com.example.healthdiary.domain.repository.HealthRepository

class ListMedicines(private val repository: HealthRepository) {
    suspend operator fun invoke(): List<Medicine> = repository.allMedicines()
}
