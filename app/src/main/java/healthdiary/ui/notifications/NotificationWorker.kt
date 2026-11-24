package healthdiary.ui.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import healthdiary.app.container
import healthdiary.data.MedicineRepository
import healthdiary.domain.NotificationKind
import healthdiary.domain.usecase.GetNotificationTextUseCase

class NotificationWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val kind = NotificationKind.valueOf(inputData.getString(KIND) ?: return Result.failure())
        val container = applicationContext.container
        container.diary.collectHealth()
        if (kind == NotificationKind.MEDICINE) {
            return remindMedicine(container.medicines)
        }
        GetNotificationTextUseCase(container.diary, container.ai)(kind)?.let {
            Notifier.show(applicationContext, kind, it)
        }
        return Result.success()
    }

    private suspend fun remindMedicine(medicines: MedicineRepository): Result {
        val id = inputData.getLong(MEDICINE_ID, -1)
        val name = inputData.getString(MEDICINE_NAME) ?: return Result.failure()
        if (!medicines.isTakenToday(id)) {
            Notifier.show(applicationContext, NotificationKind.MEDICINE, name, id.toInt())
        }
        return Result.success()
    }

    companion object {
        const val KIND = "kind"
        const val MEDICINE_ID = "medicine_id"
        const val MEDICINE_NAME = "medicine_name"
    }
}
