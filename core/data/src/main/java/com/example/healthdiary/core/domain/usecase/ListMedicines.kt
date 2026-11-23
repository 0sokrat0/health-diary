package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.model.Medicine
import com.example.healthdiary.core.domain.repository.HealthRepository

class ListMedicines(private val repository: HealthRepository) {
    suspend operator fun invoke(): List<Medicine> = repository.allMedicines()
}
