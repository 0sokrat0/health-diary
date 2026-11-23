package healthdiary.data

import healthdiary.model.ChatMessage

interface AiAdvisor {
    suspend fun ask(prompt: String): String

    suspend fun chat(context: String, history: List<ChatMessage>): String
}
