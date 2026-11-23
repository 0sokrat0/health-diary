package com.example.healthdiary.usecase

import com.example.healthdiary.entity.Day
import com.example.healthdiary.entity.todayOrEmpty
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveToday(private val repository: HealthRepository) {
    operator fun invoke(): Flow<Day> = repository.days.map { it.todayOrEmpty() }
}
