package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.model.MedicineRow
import com.example.healthdiary.core.domain.repository.HealthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveMedicineRows(private val repository: HealthRepository) {
    operator fun invoke(): Flow<List<MedicineRow>> =
        combine(repository.medicineList, repository.takenToday) { medicines, taken ->
            medicines.map { MedicineRow(it, it.id in taken) }
        }
}
