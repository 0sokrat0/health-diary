package com.example.healthdiary.data.repository

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.healthdiary.data.device.HealthConnectSync
import com.example.healthdiary.data.device.StepsCollector
import com.example.healthdiary.data.local.AppDatabase
import com.example.healthdiary.data.local.MIGRATION_1_2
import com.example.healthdiary.data.local.MIGRATION_2_3
import com.example.healthdiary.data.report.ReportPdf
import com.example.healthdiary.domain.model.Day
import com.example.healthdiary.domain.model.Intake
import com.example.healthdiary.domain.model.Medicine
import com.example.healthdiary.domain.repository.HealthRepository
import com.example.healthdiary.domain.rules.todayDate
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val INSIGHT_TTL_MS = 3 * 60 * 60 * 1000L

class HealthRepositoryImpl(private val app: Application) : HealthRepository {
    private val database =
        Room.databaseBuilder(app, AppDatabase::class.java, "health.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
    private val dao = database.dayDao()
    private val medicines = database.medicineDao()
    private val prefs = app.getSharedPreferences("health", Context.MODE_PRIVATE)
    private val lock = Mutex()
    private val _onboarded = MutableStateFlow(prefs.getBoolean("onboarded", false))

    override val days: Flow<List<Day>> = dao.lastWeek()

    override val history: Flow<List<Day>> = dao.all()

    override val onboarded: StateFlow<Boolean> = _onboarded.asStateFlow()

    override val medicineList: Flow<List<Medicine>> = medicines.all()

    override val takenToday: Flow<List<Long>> = medicines.takenOn(todayDate())

    private val _heightCm = MutableStateFlow(prefs.getInt("heightCm", 0))

    override val heightCm: StateFlow<Int> = _heightCm.asStateFlow()

    override fun saveHeight(cm: Int) {
        _heightCm.value = cm
        prefs.edit().putInt("heightCm", cm).apply()
    }

    override fun shouldAskHealthConnect(): Boolean = !prefs.getBoolean("healthConnectAsked", false)

    override fun markHealthConnectAsked() =
        prefs.edit().putBoolean("healthConnectAsked", true).apply()

    override fun finishOnboarding() {
        _onboarded.value = true
        prefs.edit().putBoolean("onboarded", true).apply()
    }

    override suspend fun changeDay(date: String, update: (Day) -> Day) = lock.withLock {
        dao.save(update(dao.find(date) ?: Day(date)))
    }

    override suspend fun saveDay(day: Day) = lock.withLock { dao.save(day) }

    override suspend fun addMedicine(name: String, time: String): Medicine =
        Medicine(medicines.add(Medicine(name = name.trim(), time = time)), name.trim(), time)

    override suspend fun deleteMedicine(id: Long) {
        medicines.deleteIntakes(id)
        medicines.delete(id)
    }

    override suspend fun allMedicines(): List<Medicine> = medicines.allOnce()

    override suspend fun setTaken(id: Long, taken: Boolean) {
        if (taken) medicines.markTaken(Intake(id, todayDate()))
        else medicines.unmark(id, todayDate())
    }

    override suspend fun isTakenToday(id: Long) =
        medicines.intakesSince(todayDate()).any { it.medicineId == id }

    override suspend fun intakes(days: Int): List<Intake> =
        medicines.intakesSince(LocalDate.now().minusDays(days - 1L).toString())

    override suspend fun collectHealth() {
        val sensorSteps = stepsFromSensor()
        val connect = HealthConnectSync.read(app)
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

    private suspend fun stepsFromSensor(): Long {
        val total = StepsCollector.read(app) ?: return 0
        val key = "stepBase_${LocalDate.now()}"
        val savedBase = prefs.getLong(key, -1)
        val base =
            if (savedBase in 0..total) {
                savedBase
            } else {
                prefs.edit().putLong(key, total).apply()
                total
            }
        return total - base
    }

    override fun cachedInsight(key: String): String? {
        val age = System.currentTimeMillis() - prefs.getLong("insight_time_$key", 0)
        return if (age < INSIGHT_TTL_MS) prefs.getString("insight_text_$key", null) else null
    }

    override fun cacheInsight(key: String, text: String) {
        prefs
            .edit()
            .putString("insight_text_$key", text)
            .putLong("insight_time_$key", System.currentTimeMillis())
            .apply()
    }

    override suspend fun createReport(days: Int): File =
        ReportPdf.create(app, lastDays(days), allMedicines(), intakes(days), heightCm.value)
}
