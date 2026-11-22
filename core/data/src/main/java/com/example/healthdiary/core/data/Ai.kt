package com.example.healthdiary.core.data

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private const val ENDPOINT = "https://openrouter.ai/api/v1/chat/completions"
private const val MODEL = "deepseek/deepseek-v4-flash"
private const val MAX_REPLY_TOKENS = 300
private const val CONNECT_TIMEOUT_MS = 15_000
private const val READ_TIMEOUT_MS = 60_000
private const val SYSTEM_PROMPT =
    "Ты дружелюбный помощник в дневнике воды и сна. Отвечай по-русски, коротко, без диагнозов и без списков. " +
        "Нормы: вода $WATER_GOAL_ML мл в день, сон 7–9 часов."

/** Текст ответа из JSON OpenRouter. */
internal fun parseReply(body: String): String =
    JSONObject(body).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim()

/** Сообщение об ошибке из JSON OpenRouter, а если формат другой, начало ответа. */
internal fun parseError(body: String): String =
    runCatching { JSONObject(body).getJSONObject("error").getString("message") }.getOrDefault(body.take(200))

/** Клиент OpenRouter: один запрос «вопрос в ответ» со встроенным ключом. */
class OpenRouterClient {
    suspend fun ask(prompt: String): String = withContext(Dispatchers.IO) {
        check(AiKey.isAvailable) { "ИИ недоступен: приложение собрано без ключа OpenRouter." }
        val messages = JSONArray()
            .put(JSONObject().put("role", "system").put("content", SYSTEM_PROMPT))
            .put(JSONObject().put("role", "user").put("content", prompt))
        val body = JSONObject().put("model", MODEL).put("max_tokens", MAX_REPLY_TOKENS).put("messages", messages)

        val connection = URL(ENDPOINT).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.doOutput = true
            connection.setRequestProperty("Authorization", "Bearer ${AiKey.value()}")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.outputStream.use { it.write(body.toString().toByteArray()) }

            val ok = connection.responseCode in 200..299
            val text = (if (ok) connection.inputStream else connection.errorStream).bufferedReader().use { it.readText() }
            if (!ok) throw IOException("OpenRouter ${connection.responseCode}: ${parseError(text)}")
            parseReply(text)
        } finally {
            connection.disconnect()
        }
    }
}

/** Ответ нейросети или null, если ключа нет, нет сети или запрос не удался: тогда блок на экране не показывается. */
suspend fun aiText(request: suspend () -> String): String? = try {
    request()
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    null
}

/** Расшифровка данных нейросетью: появляется сама при открытии экрана, свежий ответ (не старше 3 часов) берётся из кэша. */
fun HealthRepository.insight(scope: CoroutineScope, key: String, request: suspend () -> String): StateFlow<String?> =
    flow { emit(cachedInsight(key) ?: aiText(request)?.also { cacheInsight(key, it) }) }.stateIn(scope, SharingStarted.Eagerly, null)
