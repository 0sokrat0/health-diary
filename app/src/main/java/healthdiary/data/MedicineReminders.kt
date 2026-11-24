package healthdiary.data

import healthdiary.data.model.Medicine

interface MedicineReminders {
    fun schedule(medicine: Medicine)

    fun cancel(medicineId: Long)
}
