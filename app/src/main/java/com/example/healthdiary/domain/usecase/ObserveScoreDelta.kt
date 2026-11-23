package com.example.healthdiary.domain.usecase

import com.example.healthdiary.domain.model.todayOrEmpty
import com.example.healthdiary.domain.repository.HealthRepository
import com.example.healthdiary.domain.rules.healthScore
import com.example.healthdiary.domain.rules.yesterdayDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveScoreDelta(private val repository: HealthRepository) {
    operator fun invoke(): Flow<Int?> =
        repository.days.map { days ->
            days
                .firstOrNull { it.date == yesterdayDate() }
                ?.let { healthScore(days.todayOrEmpty()) - healthScore(it) }
        }
}
