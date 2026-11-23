package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.model.Day
import com.example.healthdiary.domain.repository.HealthRepository

class SaveDay(private val repository: HealthRepository) {
    suspend operator fun invoke(day: Day) = repository.saveDay(day)
}
