package com.example.healthdiary.core.data

import java.io.IOException
import java.net.HttpURLConnection
import java.net.UnknownHostException
import java.net.URL
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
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

/** Ответ нейросети в понятном для экрана виде. */
sealed interface AiState {
    data object Idle : AiState
    data object Loading : AiState
    data class Done(val text: String) : AiState
    data class Failed(val message: String) : AiState
}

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

/** Выполняет запрос к нейросети и превращает результат или ошибку в состояние для экрана. */
suspend fun aiState(request: suspend () -> String): AiState = try {
    AiState.Done(request())
} catch (e: CancellationException) {
    throw e
} catch (e: UnknownHostException) {
    AiState.Failed("Нет доступа к OpenRouter: проверьте интернет и VPN.")
} catch (e: Exception) {
    AiState.Failed(e.message ?: "Не удалось получить ответ.")
}

/** Расшифровка данных нейросетью на экране: запускается при открытии, кнопка обновляет. */
class AiAssistant(
    private val scope: CoroutineScope,
    private val repository: HealthRepository,
    private val cacheKey: String,
    private val request: suspend () -> String,
) {
    private val _state = MutableStateFlow<AiState>(AiState.Idle)
    val state: StateFlow<AiState> = _state.asStateFlow()
    val available: Boolean = AiKey.isAvailable

    init {
        // Расшифровка начинается сама: берём сегодняшний ответ из кэша или спрашиваем нейросеть
        if (available) repository.cachedInsight(cacheKey)?.let { _state.value = AiState.Done(it) } ?: ask()
    }

    /** Запрашивает свежую расшифровку и запоминает её на день. */
    fun ask() {
        scope.launch {
            _state.value = AiState.Loading
            val result = aiState(request)
            _state.value = result
            if (result is AiState.Done) repository.cacheInsight(cacheKey, result.text)
        }
    }
}
