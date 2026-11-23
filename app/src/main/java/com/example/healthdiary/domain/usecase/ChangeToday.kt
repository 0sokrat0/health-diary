package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.model.Day
import com.example.healthdiary.domain.repository.HealthRepository

class ChangeToday(private val repository: HealthRepository) {
    suspend operator fun invoke(update: (Day) -> Day) = repository.changeToday(update)
}
