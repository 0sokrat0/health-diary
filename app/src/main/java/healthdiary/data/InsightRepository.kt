package healthdiary.data

import healthdiary.data.local.PreferencesDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InsightRepository(
    private val preferences: PreferencesDataSource,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    suspend fun cached(key: String): String? = withContext(io) { preferences.insight(key) }

    suspend fun save(key: String, text: String) =
        withContext(io) {
            preferences.saveInsight(key, text)
        }
}
