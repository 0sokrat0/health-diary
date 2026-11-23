package com.example.healthdiary.usecase

import com.example.healthdiary.entity.Day

class ChangeToday(private val repository: HealthRepository) {
    suspend operator fun invoke(update: (Day) -> Day) = repository.changeToday(update)
}
