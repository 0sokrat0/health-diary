package com.example.healthdiary.usecase

class FinishOnboarding(private val repository: HealthRepository) {
    operator fun invoke() = repository.finishOnboarding()
}
