package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.model.Day
import com.example.healthdiary.domain.repository.HealthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveWeek(private val repository: HealthRepository) {
    operator fun invoke(): Flow<List<Day>> = repository.days.map { it.reversed() }
}
