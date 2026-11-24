package healthdiary.domain.usecase

import healthdiary.data.MedicineRepository
import healthdiary.data.model.Medicine
import healthdiary.domain.MedicineReminders
import healthdiary.domain.MedicineRow
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

class ObserveMedicineRowsUseCase(private val medicines: MedicineRepository) {
    operator fun invoke(): Flow<List<MedicineRow>> =
        combine(medicines.medicines, medicines.takenToday()) { list, taken ->
            list.map { MedicineRow(it, it.id in taken) }
        }
}

class AddMedicineUseCase(
    private val medicines: MedicineRepository,
    private val reminders: MedicineReminders,
) {
    suspend operator fun invoke(name: String, time: String): Medicine =
        withContext(NonCancellable) { medicines.add(name, time).also(reminders::schedule) }
}

class DeleteMedicineUseCase(
    private val medicines: MedicineRepository,
    private val reminders: MedicineReminders,
) {
    suspend operator fun invoke(id: Long) =
        withContext(NonCancellable) {
            reminders.cancel(id)
            medicines.delete(id)
        }
}

class SetMedicineTakenUseCase(private val medicines: MedicineRepository) {
    suspend operator fun invoke(id: Long, taken: Boolean) = medicines.setTaken(id, taken)
}

class IsMedicineTakenTodayUseCase(private val medicines: MedicineRepository) {
    suspend operator fun invoke(id: Long): Boolean = medicines.isTakenToday(id)
}

class RestoreRemindersUseCase(
    private val medicines: MedicineRepository,
    private val reminders: MedicineReminders,
) {
    suspend operator fun invoke() = medicines.all().forEach(reminders::schedule)
}
