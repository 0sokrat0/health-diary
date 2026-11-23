package com.example.healthdiary.core.domain.usecase

import com.example.healthdiary.core.domain.repository.HealthRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

suspend fun aiText(request: suspend () -> String): String? =
    try {
        request()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

class ObserveInsight(private val repository: HealthRepository) {
    operator fun invoke(
        scope: CoroutineScope,
        key: String,
        request: suspend () -> String,
    ): StateFlow<String?> = flow {
        emit(
            repository.cachedInsight(key)
                ?: aiText(request)?.also { repository.cacheInsight(key, it) }
        )
    }
        .stateIn(scope, SharingStarted.Eagerly, null)
}
