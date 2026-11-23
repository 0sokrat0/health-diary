package com.example.healthdiary.usecase

import com.example.healthdiary.entity.Day
import kotlinx.coroutines.flow.Flow

class ObserveHistory(private val repository: HealthRepository) {
    operator fun invoke(): Flow<List<Day>> = repository.history
}
