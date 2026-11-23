package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.model.Day
import com.example.healthdiary.core.domain.repository.HealthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveWeek(private val repository: HealthRepository) {
    operator fun invoke(): Flow<List<Day>> = repository.days.map { it.reversed() }
}
