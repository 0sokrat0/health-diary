package com.example.healthdiary.core.data

import android.app.Application
import android.content.Context
import androidx.room.Room
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Единственный источник данных для всех экранов: записи по дням в Room, мелкие настройки в SharedPreferences. */
class HealthRepository private constructor(app: Application) {
    private val dao = Room.databaseBuilder(app, AppDatabase::class.java, "health.db").addMigrations(MIGRATION_1_2).build().dayDao()
    private val prefs = app.getSharedPreferences("health", Context.MODE_PRIVATE)
    private val lock = Mutex()
    private val ai = OpenRouterClient()
    private val _onboarded = MutableStateFlow(prefs.getBoolean("onboarded", false))

    /** Последние семь записей, новые первыми. */
    val days: Flow<List<Day>> = dao.lastWeek()

    /** Все записи, новые первыми: журнал. */
    val history: Flow<List<Day>> = dao.all()

    val onboarded: StateFlow<Boolean> = _onboarded.asStateFlow()

    fun finishOnboarding() {
        _onboarded.value = true
        prefs.edit().putBoolean("onboarded", true).apply()
    }

    /** Читает запись за день и пишет обратно под замком: быстрые нажатия подряд не затирают друг друга. */
    suspend fun changeDay(date: String, update: (Day) -> Day) = lock.withLock {
        dao.save(update(dao.find(date) ?: Day(date)))
    }

    suspend fun changeToday(update: (Day) -> Day) = changeDay(LocalDate.now().toString(), update)

    /** Записывает день целиком, как его отредактировал пользователь. */
    suspend fun saveDay(day: Day) = lock.withLock { dao.save(day) }

    /** Запись за сегодня. */
    suspend fun today(): Day = days.first().todayOrEmpty()

    /** Запись за вчера, если она есть. */
    suspend fun yesterday(): Day? = days.first().firstOrNull { it.date == LocalDate.now().minusDays(1).toString() }

    /** Последние дни по возрастанию даты, для итогов недели. */
    suspend fun week(): List<Day> = days.first().reversed()

    /** Шаги за сегодня: показание шагомера минус показание при первом чтении за день (шагомер считает с загрузки телефона). */
    suspend fun collectSteps(context: Context) {
        val total = StepsCollector.read(context) ?: return
        val key = "stepBase_${LocalDate.now()}"
        val stored = prefs.getLong(key, -1)
        val base = if (stored in 0..total) stored else total.also { prefs.edit().putLong(key, it).apply() }
        changeToday { it.copy(steps = (total - base).toInt()) }
    }

    /** Ответ нейросети, уже полученный сегодня под этим ключом: повторный запрос не нужен. */
    fun cachedInsight(key: String): String? =
        prefs.getString("insight_$key", null)?.takeIf { it.startsWith("${LocalDate.now()}|") }?.substringAfter('|')

    fun cacheInsight(key: String, text: String) = prefs.edit().putString("insight_$key", "${LocalDate.now()}|$text").apply()

    suspend fun todayAdvice() = ai.ask(todayPrompt(today()))
    suspend fun weekInsight() = ai.ask(weekPrompt(week()))
    suspend fun reminder(hour: Int) = ai.ask(reminderPrompt(today(), hour))
    suspend fun morning() = ai.ask(morningPrompt(yesterday()))
    suspend fun bedtime() = ai.ask(bedtimePrompt(today()))

    companion object {
        @Volatile private var instance: HealthRepository? = null

        fun get(app: Application): HealthRepository =
            instance ?: synchronized(this) { instance ?: HealthRepository(app).also { instance = it } }
    }
}
