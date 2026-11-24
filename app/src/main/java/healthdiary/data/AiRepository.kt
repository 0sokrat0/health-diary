package healthdiary.data

import healthdiary.data.model.ChatMessage
import healthdiary.data.remote.AiRemoteDataSource

class AiRepository(private val remote: AiRemoteDataSource) {
    suspend fun ask(prompt: String): String = remote.ask(prompt)

    suspend fun chat(context: String, history: List<ChatMessage>): String =
        remote.chat(context, history)
}
