package com.example.healthdiary.usecase

import com.example.healthdiary.entity.Day

class SaveDay(private val repository: HealthRepository) {
    suspend operator fun invoke(day: Day) = repository.saveDay(day)
}
