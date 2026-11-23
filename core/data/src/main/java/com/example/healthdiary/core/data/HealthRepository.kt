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

private const val INSIGHT_TTL_MS = 3 * 60 * 60 * 1000L

class HealthRepository private constructor(app: Application) {
    private val database =
        Room.databaseBuilder(app, AppDatabase::class.java, "health.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
    private val dao = database.dayDao()
    private val medicines = database.medicineDao()
    private val prefs = app.getSharedPreferences("health", Context.MODE_PRIVATE)
    private val lock = Mutex()
    private val ai = OpenRouterClient()
    private val _onboarded = MutableStateFlow(prefs.getBoolean("onboarded", false))

    val days: Flow<List<Day>> = dao.lastWeek()

    val history: Flow<List<Day>> = dao.all()

    val onboarded: StateFlow<Boolean> = _onboarded.asStateFlow()

    val medicineList: Flow<List<Medicine>> = medicines.all()

    val takenToday: Flow<List<Long>> = medicines.takenOn(todayDate())

    private val _heightCm = MutableStateFlow(prefs.getInt("heightCm", 0))

    val heightCm: StateFlow<Int> = _heightCm.asStateFlow()

    fun saveHeight(cm: Int) {
        _heightCm.value = cm
        prefs.edit().putInt("heightCm", cm).apply()
    }

    fun shouldAskHealthConnect(): Boolean = !prefs.getBoolean("healthConnectAsked", false)

    fun markHealthConnectAsked() = prefs.edit().putBoolean("healthConnectAsked", true).apply()

    fun finishOnboarding() {
        _onboarded.value = true
        prefs.edit().putBoolean("onboarded", true).apply()
    }

    suspend fun changeDay(date: String, update: (Day) -> Day) = lock.withLock {
        dao.save(update(dao.find(date) ?: Day(date)))
    }

    suspend fun changeToday(update: (Day) -> Day) = changeDay(todayDate(), update)

    suspend fun saveDay(day: Day) = lock.withLock { dao.save(day) }

    suspend fun addMedicine(name: String, time: String): Medicine =
        Medicine(medicines.add(Medicine(name = name.trim(), time = time)), name.trim(), time)

    suspend fun deleteMedicine(id: Long) {
        medicines.deleteIntakes(id)
        medicines.delete(id)
    }

    suspend fun allMedicines(): List<Medicine> = medicines.allOnce()

    suspend fun setTaken(id: Long, taken: Boolean, date: String = todayDate()) =
        if (taken) medicines.markTaken(Intake(id, date)) else medicines.unmark(id, date)

    suspend fun isTakenToday(id: Long) =
        medicines.intakesSince(todayDate()).any { it.medicineId == id }

    suspend fun intakes(days: Int): List<Intake> =
        medicines.intakesSince(LocalDate.now().minusDays(days - 1L).toString())

    suspend fun lastDays(days: Int): List<Day> = history.first().take(days).reversed()

    suspend fun today(): Day = days.first().todayOrEmpty()

    suspend fun yesterday(): Day? = days.first().firstOrNull { it.date == yesterdayDate() }

    suspend fun week(): List<Day> = days.first().reversed()

    suspend fun collectHealth(context: Context) {
        val sensorSteps =
            StepsCollector.read(context)?.let { total ->
                val key = "stepBase_${LocalDate.now()}"
                val stored = prefs.getLong(key, -1)
                val base =
                    if (stored in 0..total) stored
                    else total.also { prefs.edit().putLong(key, it).apply() }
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

    fun cachedInsight(key: String): String? {
        val (time, text) =
            (prefs.getString("insight2_$key", null) ?: return null).split('|', limit = 2)
        return text.takeIf {
            System.currentTimeMillis() - (time.toLongOrNull() ?: 0) < INSIGHT_TTL_MS
        }
    }

    fun cacheInsight(key: String, text: String) =
        prefs.edit().putString("insight2_$key", "${System.currentTimeMillis()}|$text").apply()

    suspend fun ask(prompt: String) = ai.ask(prompt)

    companion object {
        @Volatile private var instance: HealthRepository? = null

        fun get(app: Application): HealthRepository =
            instance
                ?: synchronized(this) { instance ?: HealthRepository(app).also { instance = it } }
    }
}
