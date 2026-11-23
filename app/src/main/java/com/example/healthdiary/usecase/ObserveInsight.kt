package com.example.healthdiary.usecase

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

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
    ): StateFlow<String?> {
        val insight = MutableStateFlow<String?>(null)
        scope.launch {
            insight.value =
                repository.cachedInsight(key)
                    ?: aiText(request)?.also { repository.cacheInsight(key, it) }
        }
        return insight
    }
}
