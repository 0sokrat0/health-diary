package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.HealthRepository

class SaveHeight(private val repository: HealthRepository) {
    operator fun invoke(cm: Int) = repository.saveHeight(cm)
}
