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
    private val database = Room.databaseBuilder(app, AppDatabase::class.java, "health.db").addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()
    private val dao = database.dayDao()
    private val medicines = database.medicineDao()
    private val prefs = app.getSharedPreferences("health", Context.MODE_PRIVATE)
    private val lock = Mutex()
    private val ai = OpenRouterClient()
    private val _onboarded = MutableStateFlow(prefs.getBoolean("onboarded", false))

    /** Последние семь записей, новые первыми. */
    val days: Flow<List<Day>> = dao.lastWeek()

    /** Все записи, новые первыми: журнал. */
    val history: Flow<List<Day>> = dao.all()

    val onboarded: StateFlow<Boolean> = _onboarded.asStateFlow()

    /** Все лекарства по времени приёма. */
    val medicineList: Flow<List<Medicine>> = medicines.all()

    /** Номера лекарств, отмеченных «принял» сегодня. */
    val takenToday: Flow<List<Long>> = medicines.takenOn(LocalDate.now().toString())

    private val _heightCm = MutableStateFlow(prefs.getInt("heightCm", 0))

    /** Рост в сантиметрах для ИМТ; 0, пока не задан. */
    val heightCm: StateFlow<Int> = _heightCm.asStateFlow()

    fun saveHeight(cm: Int) {
        _heightCm.value = cm
        prefs.edit().putInt("heightCm", cm).apply()
    }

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

    suspend fun addMedicine(name: String, time: String): Medicine = Medicine(medicines.add(Medicine(name = name.trim(), time = time)), name.trim(), time)

    suspend fun deleteMedicine(id: Long) {
        medicines.deleteIntakes(id)
        medicines.delete(id)
    }

    suspend fun allMedicines(): List<Medicine> = medicines.allOnce()

    suspend fun setTaken(id: Long, taken: Boolean, date: String = LocalDate.now().toString()) =
        if (taken) medicines.markTaken(Intake(id, date)) else medicines.unmark(id, date)

    /** Принято ли лекарство сегодня. */
    suspend fun isTakenToday(id: Long) = medicines.intakesSince(LocalDate.now().toString()).any { it.medicineId == id }

    /** Отметки приёма за последние [days] дней. */
    suspend fun intakes(days: Int): List<Intake> = medicines.intakesSince(LocalDate.now().minusDays(days - 1L).toString())

    /** Записи последних [days] дней по возрастанию даты. */
    suspend fun lastDays(days: Int): List<Day> = history.first().take(days).reversed()

    /** Запись за сегодня. */
    suspend fun today(): Day = days.first().todayOrEmpty()

    /** Запись за вчера, если она есть. */
    suspend fun yesterday(): Day? = days.first().firstOrNull { it.date == LocalDate.now().minusDays(1).toString() }

    /** Последние дни по возрастанию даты, для итогов недели. */
    suspend fun week(): List<Day> = days.first().reversed()

    /**
     * Собирает данные дня сами: шаги с шагомера телефона (показание минус показание при первом чтении за день) и,
     * если дано разрешение, шаги, сон, пульс и тренировки из Health Connect. Шагов берётся больше из двух источников.
     */
    suspend fun collectHealth(context: Context) {
        val sensorSteps = StepsCollector.read(context)?.let { total ->
            val key = "stepBase_${LocalDate.now()}"
            val stored = prefs.getLong(key, -1)
            val base = if (stored in 0..total) stored else total.also { prefs.edit().putLong(key, it).apply() }
            total - base
        } ?: 0L
        val connect = HealthConnectSync.read(context)
        if (sensorSteps == 0L && connect == null) return
        changeToday {
            it.copy(
                steps = maxOf(sensorSteps, connect?.steps ?: 0L).toInt(),
                sleepHours = connect?.sleepHours?.takeIf { hours -> hours > 0f } ?: it.sleepHours,
                pulse = connect?.pulse?.takeIf { bpm -> bpm > 0 } ?: it.pulse,
                workoutMin = connect?.workoutMin ?: it.workoutMin,
            )
        }
    }

    /** Ответ нейросети, уже полученный сегодня под этим ключом: повторный запрос не нужен. */
    fun cachedInsight(key: String): String? =
        prefs.getString("insight_$key", null)?.takeIf { it.startsWith("${LocalDate.now()}|") }?.substringAfter('|')

    fun cacheInsight(key: String, text: String) = prefs.edit().putString("insight_$key", "${LocalDate.now()}|$text").apply()

    suspend fun todayAdvice() = ai.ask(todayPrompt(today()))
    suspend fun weekInsight() = ai.ask(weekPrompt(week()))
    suspend fun correlations() = ai.ask(correlationPrompt(lastDays(30)))
    suspend fun reminder(hour: Int) = ai.ask(reminderPrompt(today(), hour))
    suspend fun morning() = ai.ask(morningPrompt(yesterday()))
    suspend fun bedtime() = ai.ask(bedtimePrompt(today()))

    companion object {
        @Volatile private var instance: HealthRepository? = null

        fun get(app: Application): HealthRepository =
            instance ?: synchronized(this) { instance ?: HealthRepository(app).also { instance = it } }
    }
}
