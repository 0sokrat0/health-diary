package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.model.Day
import com.example.healthdiary.core.domain.repository.HealthRepository

class ChangeToday(private val repository: HealthRepository) {
    suspend operator fun invoke(update: (Day) -> Day) = repository.changeToday(update)
}
