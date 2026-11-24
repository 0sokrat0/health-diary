package healthdiary.ui.notifications

import android.content.Context
import healthdiary.domain.Medicine
import healthdiary.domain.MedicineReminders

class WorkManagerReminders(private val context: Context) : MedicineReminders {
    override fun schedule(medicine: Medicine) =
        NotificationScheduler.scheduleMedicine(context, medicine)

    override fun cancel(medicineId: Long) =
        NotificationScheduler.cancelMedicine(context, medicineId)
}
