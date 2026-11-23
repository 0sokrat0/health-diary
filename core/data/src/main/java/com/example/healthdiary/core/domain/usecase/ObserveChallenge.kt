package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.rules.Challenge
import com.example.healthdiary.core.domain.rules.challengeFor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveChallenge(private val observeToday: ObserveToday) {
    operator fun invoke(): Flow<Challenge> = observeToday().map { challengeFor(it) }
}
