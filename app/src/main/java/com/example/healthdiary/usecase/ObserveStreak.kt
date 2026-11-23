package com.example.healthdiary.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveStreak(private val repository: HealthRepository) {
    operator fun invoke(): Flow<Int> = repository.history.map { dayStreak(it) }
}
