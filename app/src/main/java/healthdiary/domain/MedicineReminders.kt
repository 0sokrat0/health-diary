package healthdiary.domain

interface MedicineReminders {
    fun schedule(medicine: Medicine)

    fun cancel(medicineId: Long)
}
