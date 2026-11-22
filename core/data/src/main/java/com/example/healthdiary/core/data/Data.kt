package com.example.healthdiary.core.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

/** Запись за один день. Ключ даты "2026-11-22" сортируется как текст. */
@Entity(tableName = "day")
data class Day(
    @PrimaryKey val date: String,
    val waterMl: Int = 0,
    val sleepHours: Float = 0f,
    val mood: Int = 0, // 1..5, 0 значит «не отмечено»
    val steps: Int = 0,
    val coffee: Int = 0,
    val pulse: Int = 0, // средний пульс за день из Health Connect, 0 значит «нет данных»
    val workoutMin: Int = 0, // минуты тренировок из Health Connect
    val weightKg: Float = 0f, // 0 значит «не отмечен»
    val symptoms: String = "", // теги через запятую
    val note: String = "",
)

/** Лекарство или витамин: время приёма в формате "08:30". */
@Entity(tableName = "medicine")
data class Medicine(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val time: String)

/** Отметка «принял» за день. */
@Entity(tableName = "intake", primaryKeys = ["medicineId", "date"])
data class Intake(val medicineId: Long, val date: String)

@Dao
interface DayDao {
    @Query("SELECT * FROM day ORDER BY date DESC LIMIT 7")
    fun lastWeek(): Flow<List<Day>>

    @Query("SELECT * FROM day ORDER BY date DESC")
    fun all(): Flow<List<Day>>

    @Query("SELECT * FROM day WHERE date = :date")
    suspend fun find(date: String): Day?

    @Upsert
    suspend fun save(day: Day)
}

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicine ORDER BY time")
    fun all(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicine ORDER BY time")
    suspend fun allOnce(): List<Medicine>

    @Insert
    suspend fun add(medicine: Medicine): Long

    @Query("DELETE FROM medicine WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM intake WHERE medicineId = :id")
    suspend fun deleteIntakes(id: Long)

    @Query("SELECT medicineId FROM intake WHERE date = :date")
    fun takenOn(date: String): Flow<List<Long>>

    @Query("SELECT * FROM intake WHERE date >= :from")
    suspend fun intakesSince(from: String): List<Intake>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markTaken(intake: Intake)

    @Query("DELETE FROM intake WHERE medicineId = :id AND date = :date")
    suspend fun unmark(id: Long, date: String)
}

@Database(entities = [Day::class, Medicine::class, Intake::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dayDao(): DayDao
    abstract fun medicineDao(): MedicineDao
}

/** Запись за сегодня из списка последних дней или пустая, если сегодня ещё ничего не вносили. */
fun List<Day>.todayOrEmpty(): Day = firstOrNull { it.date == java.time.LocalDate.now().toString() } ?: Day(java.time.LocalDate.now().toString())

/** Версия 1 хранила только воду, сон и самочувствие: новые поля начинаются с нуля, старые записи сохраняются. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE day ADD COLUMN steps INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE day ADD COLUMN coffee INTEGER NOT NULL DEFAULT 0")
    }
}

/** Версия 3: пульс, тренировки, вес, симптомы, заметка и таблицы лекарств. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE day ADD COLUMN pulse INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE day ADD COLUMN workoutMin INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE day ADD COLUMN weightKg REAL NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE day ADD COLUMN symptoms TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE day ADD COLUMN note TEXT NOT NULL DEFAULT ''")
        db.execSQL("CREATE TABLE IF NOT EXISTS medicine (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, time TEXT NOT NULL)")
        db.execSQL("CREATE TABLE IF NOT EXISTS intake (medicineId INTEGER NOT NULL, date TEXT NOT NULL, PRIMARY KEY(medicineId, date))")
    }
}
