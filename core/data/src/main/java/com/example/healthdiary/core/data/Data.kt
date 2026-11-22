package com.example.healthdiary.core.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Запись за один день: вода, сон, самочувствие, шаги с датчика телефона и чашки кофе. Ключ даты "2026-11-22" сортируется как текст. */
@Entity(tableName = "day")
data class Day(
    @PrimaryKey val date: String,
    val waterMl: Int = 0,
    val sleepHours: Float = 0f,
    val mood: Int = 0, // 1..5, 0 значит «не отмечено»
    val steps: Int = 0,
    val coffee: Int = 0,
)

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

@Database(entities = [Day::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dayDao(): DayDao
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
