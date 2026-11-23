package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.model.Day
import com.example.healthdiary.core.domain.model.todayOrEmpty
import com.example.healthdiary.core.domain.repository.HealthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveToday(private val repository: HealthRepository) {
    operator fun invoke(): Flow<Day> = repository.days.map { it.todayOrEmpty() }
}
