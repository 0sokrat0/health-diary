package com.example.healthdiary.usecase

import com.example.healthdiary.entity.MedicineRow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveMedicineRows(private val repository: HealthRepository) {
    operator fun invoke(): Flow<List<MedicineRow>> =
        combine(repository.medicineList, repository.takenToday) { medicines, taken ->
            medicines.map { MedicineRow(it, it.id in taken) }
        }
}
