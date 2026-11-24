package healthdiary.ui.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import healthdiary.app.container
import healthdiary.domain.NotificationKind
import healthdiary.domain.usecase.CollectHealthUseCase
import healthdiary.domain.usecase.GetNotificationTextUseCase
import healthdiary.domain.usecase.IsMedicineTakenTodayUseCase

class NotificationWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val kind = NotificationKind.valueOf(inputData.getString(KIND) ?: return Result.failure())
        val container = applicationContext.container
        CollectHealthUseCase(container.diary)()
        if (kind == NotificationKind.MEDICINE) {
            return remindMedicine(IsMedicineTakenTodayUseCase(container.medicines))
        }
        GetNotificationTextUseCase(container.diary, container.ai)(kind)?.let {
            Notifier.show(applicationContext, kind, it)
        }
        return Result.success()
    }

    private suspend fun remindMedicine(isTakenToday: IsMedicineTakenTodayUseCase): Result {
        val id = inputData.getLong(MEDICINE_ID, -1)
        val name = inputData.getString(MEDICINE_NAME) ?: return Result.failure()
        if (!isTakenToday(id)) {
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
