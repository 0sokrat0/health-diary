package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.HealthRepository

class FinishOnboarding(private val repository: HealthRepository) {
    operator fun invoke() = repository.finishOnboarding()
}
