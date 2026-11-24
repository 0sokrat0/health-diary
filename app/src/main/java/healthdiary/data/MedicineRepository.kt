package healthdiary.data

import healthdiary.data.local.IntakeEntity
import healthdiary.data.local.MedicineDao
import healthdiary.data.local.toEntity
import healthdiary.data.local.toModel
import healthdiary.data.model.Intake
import healthdiary.data.model.Medicine
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

class MedicineRepository(
    private val dao: MedicineDao,
    private val reminders: MedicineReminders,
) {
    val medicines: Flow<List<Medicine>> = dao.all().map { list -> list.map { it.toModel() } }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun takenToday(): Flow<List<Long>> = currentDate().flatMapLatest { dao.takenOn(it) }

    suspend fun all(): List<Medicine> = dao.allOnce().map { it.toModel() }

    suspend fun add(name: String, time: String): Medicine {
        val medicine = Medicine(name = name.trim(), time = time)
        return medicine.copy(id = dao.add(medicine.toEntity())).also(reminders::schedule)
    }

    suspend fun delete(id: Long) {
        reminders.cancel(id)
        dao.deleteWithIntakes(id)
    }

    suspend fun restoreReminders() = all().forEach(reminders::schedule)

    suspend fun setTaken(id: Long, taken: Boolean) {
        if (!taken) return dao.unmark(id, todayDate())
        if (dao.allOnce().any { it.id == id }) dao.markTaken(IntakeEntity(id, todayDate()))
    }

    suspend fun isTakenToday(id: Long): Boolean =
        dao.intakesSince(todayDate()).any { it.medicineId == id }

    suspend fun intakes(days: Int): List<Intake> =
        dao.intakesSince(LocalDate.now().minusDays(days - 1L).toString()).map { it.toModel() }
}
