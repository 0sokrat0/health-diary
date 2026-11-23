package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.HealthRepository
import com.example.healthdiary.core.domain.rules.dayStreak
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveStreak(private val repository: HealthRepository) {
    operator fun invoke(): Flow<Int> = repository.history.map { dayStreak(it) }
}
