package com.example.healthdiary.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveChallenge(private val observeToday: ObserveToday) {
    operator fun invoke(): Flow<Challenge> = observeToday().map { challengeFor(it) }
}
