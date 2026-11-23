package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.repository.HealthRepository

class FinishOnboarding(private val repository: HealthRepository) {
    operator fun invoke() = repository.finishOnboarding()
}
