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
private const val MODEL = "deepseek/deepseek-v4.1-flash-1214"
private const val MAX_REPLY_TOKENS = 400
private const val CONNECT_TIMEOUT_MS = 15_000
private const val READ_TIMEOUT_MS = 60_000
private const val SYSTEM_PROMPT =
    "Ты личный health-коуч в дневнике воды и сна: живой, чуть ироничный, говоришь на «вы» " +
        "и по-русски. Опирайся только на цифры пользователя, называй их прямо. " +
        "Вместо общих слов давай одно конкретное действие с временем или количеством " +
        "(например «выпейте 300 мл до 15:00»). Без диагнозов, списков и эмодзи. " +
        "Нормы: вода $WATER_GOAL_ML мл в день, сон 7-9 часов, шаги $STEPS_GOAL."

internal fun parseReply(body: String): String {
    val choice = JSONObject(body).getJSONArray("choices").getJSONObject(0)
    val message = choice.getJSONObject("message")
    check(!message.isNull("content")) {
        "Пустой ответ модели: ${choice.optString("finish_reason")}"
    }
    return message.getString("content").trim()
}

internal fun parseError(body: String): String = runCatching {
    JSONObject(body).getJSONObject("error").getString("message")
}
    .getOrDefault(body.take(200))

class OpenRouterClient {
    suspend fun ask(prompt: String): String =
        withContext(Dispatchers.IO) {
            check(AiKey.isAvailable) { "ИИ недоступен: приложение собрано без ключа OpenRouter." }
            val messages =
                JSONArray()
                    .put(JSONObject().put("role", "system").put("content", SYSTEM_PROMPT))
                    .put(JSONObject().put("role", "user").put("content", prompt))
            val body =
                JSONObject()
                    .put("model", MODEL)
                    .put("max_tokens", MAX_REPLY_TOKENS)
                    .put("reasoning", JSONObject().put("enabled", false))
                    .put("messages", messages)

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
                val text =
                    (if (ok) connection.inputStream else connection.errorStream)
                        .bufferedReader()
                        .use { it.readText() }
                if (!ok) {
                    throw IOException("OpenRouter ${connection.responseCode}: ${parseError(text)}")
                }
                parseReply(text)
            } finally {
                connection.disconnect()
            }
        }
}

suspend fun aiText(request: suspend () -> String): String? =
    try {
        request()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

fun HealthRepository.insight(
    scope: CoroutineScope,
    key: String,
    request: suspend () -> String,
): StateFlow<String?> = flow {
    emit(cachedInsight(key) ?: aiText(request)?.also { cacheInsight(key, it) })
}
    .stateIn(scope, SharingStarted.Eagerly, null)
