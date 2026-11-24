package healthdiary.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class MedicineUseCase(
    private val repo: HealthRepository,
    private val reminders: MedicineReminders,
) {
    fun observeRows(): Flow<List<MedicineRow>> =
        combine(repo.medicineList, repo.takenToday) { medicines, taken ->
            medicines.map { MedicineRow(it, it.id in taken) }
        }

    suspend fun list(): List<Medicine> = repo.allMedicines()

    suspend fun add(name: String, time: String): Medicine =
        repo.addMedicine(name, time).also(reminders::schedule)

    suspend fun delete(id: Long) {
        reminders.cancel(id)
        repo.deleteMedicine(id)
    }

    suspend fun setTaken(id: Long, taken: Boolean) = repo.setTaken(id, taken)

    suspend fun isTakenToday(id: Long): Boolean = repo.isTakenToday(id)
}
