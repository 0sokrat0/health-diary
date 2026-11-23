package com.example.healthdiary.data.remote

import com.example.healthdiary.domain.model.ChatMessage
import com.example.healthdiary.domain.repository.AiAdvisor
import com.example.healthdiary.domain.rules.STEPS_GOAL
import com.example.healthdiary.domain.rules.WATER_GOAL_ML
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private const val ENDPOINT = "https://ai.193-46-217-239.sslip.io/api/v1/chat/completions"
private const val MODEL = "deepseek/deepseek-v4.1-flash-1214"
private const val MAX_REPLY_TOKENS = 400
private const val CONNECT_TIMEOUT_MS = 15_000
private const val READ_TIMEOUT_MS = 60_000
private const val CHAT_RULES =
    "Это диалог: отвечай на вопрос пользователя в 2-4 предложениях, " +
        "если вопрос не про здоровье, мягко верни разговор к теме."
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

class OpenRouterClient : AiAdvisor {
    override suspend fun ask(prompt: String): String =
        reply(SYSTEM_PROMPT, listOf(ChatMessage(prompt, fromUser = true)))

    override suspend fun chat(context: String, history: List<ChatMessage>): String =
        reply("$SYSTEM_PROMPT $CHAT_RULES\n$context", history)

    private suspend fun reply(system: String, history: List<ChatMessage>): String =
        withContext(Dispatchers.IO) {
            check(AiKey.isAvailable) { "ИИ недоступен: приложение собрано без токена ИИ." }
            parseReply(post(requestBody(system, history)))
        }

    private fun requestBody(system: String, history: List<ChatMessage>): JSONObject {
        val messages = JSONArray().put(message("system", system))
        history.forEach { messages.put(message(if (it.fromUser) "user" else "assistant", it.text)) }
        return JSONObject()
            .put("model", MODEL)
            .put("max_tokens", MAX_REPLY_TOKENS)
            .put("reasoning", JSONObject().put("enabled", false))
            .put("messages", messages)
    }

    private fun message(role: String, content: String) =
        JSONObject().put("role", role).put("content", content)

    private fun post(body: JSONObject): String {
        val connection = URL(ENDPOINT).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.doOutput = true
            connection.setRequestProperty("Authorization", "Bearer ${AiKey.value()}")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.outputStream.use { it.write(body.toString().toByteArray()) }
            val isSuccess = connection.responseCode in 200..299
            val stream = if (isSuccess) connection.inputStream else connection.errorStream
            val text = stream.bufferedReader().use { it.readText() }
            if (!isSuccess)
                throw IOException("OpenRouter ${connection.responseCode}: ${parseError(text)}")
            return text
        } finally {
            connection.disconnect()
        }
    }
}
