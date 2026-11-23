package com.example.healthdiary.usecase

class SaveHeight(private val repository: HealthRepository) {
    operator fun invoke(cm: Int) = repository.saveHeight(cm)
}
