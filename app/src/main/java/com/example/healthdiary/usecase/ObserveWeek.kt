package com.example.healthdiary.usecase

import com.example.healthdiary.entity.Day
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveWeek(private val repository: HealthRepository) {
    operator fun invoke(): Flow<List<Day>> = repository.days.map { it.reversed() }
}
