package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.repository.HealthRepository
import com.example.healthdiary.domain.rules.dayStreak
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveStreak(private val repository: HealthRepository) {
    operator fun invoke(): Flow<Int> = repository.history.map { dayStreak(it) }
}
