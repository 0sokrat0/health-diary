package healthdiary.app

import android.content.Context
import healthdiary.data.MedicineReminders
import healthdiary.data.model.Medicine
import healthdiary.ui.notifications.NotificationScheduler

class WorkManagerReminders(private val context: Context) : MedicineReminders {
    override fun schedule(medicine: Medicine) =
        NotificationScheduler.scheduleMedicine(context, medicine)

    override fun cancel(medicineId: Long) =
        NotificationScheduler.cancelMedicine(context, medicineId)
}
