package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.model.Day
import com.example.healthdiary.core.domain.repository.HealthRepository

class SaveDay(private val repository: HealthRepository) {
    suspend operator fun invoke(day: Day) = repository.saveDay(day)
}
