package com.example.healthdiary.usecase

import com.example.healthdiary.entity.healthScore
import com.example.healthdiary.entity.todayOrEmpty
import com.example.healthdiary.entity.yesterdayDate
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
