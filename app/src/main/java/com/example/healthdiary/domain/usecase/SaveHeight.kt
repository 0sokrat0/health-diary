package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.repository.HealthRepository

class SaveHeight(private val repository: HealthRepository) {
    operator fun invoke(cm: Int) = repository.saveHeight(cm)
}
