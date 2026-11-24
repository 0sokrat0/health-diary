package healthdiary.data

import android.app.Application
import androidx.room.Room
import androidx.room.withTransaction
import healthdiary.data.device.HealthConnectSync
import healthdiary.data.device.StepsCollector
import healthdiary.data.local.AppDatabase
import healthdiary.data.local.AppPrefs
import healthdiary.data.local.MIGRATION_1_2
import healthdiary.data.local.MIGRATION_2_3
import healthdiary.data.report.ReportPdf
import healthdiary.domain.Day
import healthdiary.domain.HealthRepository
import healthdiary.domain.Intake
import healthdiary.domain.Medicine
import healthdiary.domain.todayDate
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class HealthRepositoryImpl(private val app: Application) : HealthRepository {
    private val database =
        Room.databaseBuilder(app, AppDatabase::class.java, "health.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
    private val dao = database.dayDao()
    private val medicines = database.medicineDao()
    private val prefs = AppPrefs(app)
    private val lock = Mutex()
    private val _onboarded = MutableStateFlow(prefs.onboarded)

    override val days: Flow<List<Day>> = dao.lastWeek()

    override val history: Flow<List<Day>> = dao.all()

    override val onboarded: StateFlow<Boolean> = _onboarded.asStateFlow()

    override val medicineList: Flow<List<Medicine>> = medicines.all()

    override val takenToday: Flow<List<Long>> = medicines.takenOn(todayDate())

    private val _heightCm = MutableStateFlow(prefs.heightCm)

    override val heightCm: StateFlow<Int> = _heightCm.asStateFlow()

    override fun saveHeight(cm: Int) {
        _heightCm.value = cm
        prefs.heightCm = cm
    }

    override suspend fun shouldAskHealthConnect(): Boolean =
        !prefs.healthConnectAsked &&
            HealthConnectSync.isAvailable(app) &&
            !HealthConnectSync.hasPermissions(app)

    override fun markHealthConnectAsked() {
        prefs.healthConnectAsked = true
    }

    override fun finishOnboarding() {
        _onboarded.value = true
        prefs.onboarded = true
    }

    override suspend fun changeDay(date: String, update: (Day) -> Day) = lock.withLock {
        dao.save(update(dao.find(date) ?: Day(date)))
    }

    override suspend fun saveDay(day: Day) = lock.withLock { dao.save(day) }

    override suspend fun addMedicine(name: String, time: String): Medicine =
        Medicine(medicines.add(Medicine(name = name.trim(), time = time)), name.trim(), time)

    override suspend fun deleteMedicine(id: Long) = database.withTransaction {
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
        val today = LocalDate.now().toString()
        val savedBase = prefs.stepBase(today)
        val base =
            if (savedBase in 0..total) {
                savedBase
            } else {
                prefs.saveStepBase(today, total)
                total
            }
        return total - base
    }

    override fun cachedInsight(key: String): String? = prefs.insight(key)

    override fun cacheInsight(key: String, text: String) = prefs.saveInsight(key, text)

    override suspend fun createReport(days: Int): File =
        withContext(Dispatchers.IO) {
            ReportPdf.create(app, lastDays(days), allMedicines(), intakes(days), heightCm.value)
        }
}
