package healthdiary.ui.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import healthdiary.app.graph
import healthdiary.domain.MedicineUseCase
import healthdiary.domain.NotificationKind

class NotificationWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val kind = NotificationKind.valueOf(inputData.getString(KIND) ?: return Result.failure())
        val graph = applicationContext.graph
        graph.diary.collectHealth()
        if (kind == NotificationKind.MEDICINE) return remindMedicine(graph.medicines)
        textFor(kind, graph)?.let { Notifier.show(applicationContext, kind, it) }
        return Result.success()
    }

    private suspend fun remindMedicine(medicines: MedicineUseCase): Result {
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
