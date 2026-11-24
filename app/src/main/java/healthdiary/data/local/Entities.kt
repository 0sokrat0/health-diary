package healthdiary.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import healthdiary.data.model.Day
import healthdiary.data.model.Intake
import healthdiary.data.model.Medicine

@Entity(tableName = "day")
data class DayEntity(
    @PrimaryKey val date: String,
    val waterMl: Int,
    val sleepHours: Float,
    val mood: Int,
    val steps: Int,
    val coffee: Int,
    val pulse: Int,
    val workoutMin: Int,
    val weightKg: Float,
    val symptoms: String,
    val note: String,
)

@Entity(tableName = "medicine")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val name: String,
    val time: String,
)

@Entity(tableName = "intake", primaryKeys = ["medicineId", "date"])
data class IntakeEntity(val medicineId: Long, val date: String)

fun DayEntity.toModel() =
    Day(date, waterMl, sleepHours, mood, steps, coffee, pulse, workoutMin, weightKg, symptoms, note)

fun Day.toEntity() =
    DayEntity(
        date,
        waterMl,
        sleepHours,
        mood,
        steps,
        coffee,
        pulse,
        workoutMin,
        weightKg,
        symptoms,
        note,
    )

fun MedicineEntity.toModel() = Medicine(id, name, time)

fun Medicine.toEntity() = MedicineEntity(id, name, time)

fun IntakeEntity.toModel() = Intake(medicineId, date)

fun Intake.toEntity() = IntakeEntity(medicineId, date)
