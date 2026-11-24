package healthdiary.data

import healthdiary.data.device.HealthConnectDataSource
import healthdiary.data.device.StepCounterDataSource
import healthdiary.data.local.DayDao
import healthdiary.data.local.PreferencesDataSource
import healthdiary.data.local.toEntity
import healthdiary.data.local.toModel
import healthdiary.data.model.Day
import healthdiary.domain.today
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class DiaryRepository(
    private val dayDao: DayDao,
    private val preferences: PreferencesDataSource,
    private val stepCounter: StepCounterDataSource,
    private val healthConnect: HealthConnectDataSource,
) {
    private val lock = Mutex()

    val recentDays: Flow<List<Day>> = dayDao.lastWeek().map { days -> days.map { it.toModel() } }

    val history: Flow<List<Day>> = dayDao.all().map { days -> days.map { it.toModel() } }

    suspend fun changeDay(date: String, update: (Day) -> Day) = lock.withLock {
        dayDao.save(update(dayDao.find(date)?.toModel() ?: Day(date)).toEntity())
    }

    suspend fun saveDay(day: Day) = lock.withLock { dayDao.save(day.toEntity()) }

    suspend fun collectHealth() {
        val sensorSteps = stepsFromSensor()
        val connect = healthConnect.read()
        if (sensorSteps == 0L && connect == null) return
        changeDay(todayDate()) {
            it.copy(
                steps = maxOf(sensorSteps, connect?.steps ?: 0L).toInt(),
                sleepHours = connect?.sleepHours?.takeIf { hours -> hours > 0f } ?: it.sleepHours,
                pulse = connect?.pulse?.takeIf { bpm -> bpm > 0 } ?: it.pulse,
                workoutMin = connect?.workoutMin ?: it.workoutMin,
            )
        }
    }

    private suspend fun stepsFromSensor(): Long {
        val total = stepCounter.read() ?: return 0
        val today = LocalDate.now().toString()
        val savedBase = preferences.stepBase(today)
        val base =
            if (savedBase in 0..total) {
                savedBase
            } else {
                preferences.saveStepBase(today, total)
                total
            }
        return total - base
    }
}
