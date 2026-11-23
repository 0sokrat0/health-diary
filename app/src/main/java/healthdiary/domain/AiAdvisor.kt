package healthdiary.domain

interface AiAdvisor {
    suspend fun ask(prompt: String): String

    suspend fun chat(context: String, history: List<ChatMessage>): String
}
