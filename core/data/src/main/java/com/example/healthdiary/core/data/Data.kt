package com.example.healthdiary.core.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Запись за один день: выпито воды, сон и самочувствие. Ключ даты "2026-11-22" сортируется как текст. */
@Entity(tableName = "day")
data class Day(
    @PrimaryKey val date: String,
    val waterMl: Int = 0,
    val sleepHours: Float = 0f,
    val mood: Int = 0, // 1..5, 0 значит «не отмечено»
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

@Database(entities = [Day::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dayDao(): DayDao
}

/** Запись за сегодня из списка последних дней или пустая, если сегодня ещё ничего не вносили. */
fun List<Day>.todayOrEmpty(): Day = firstOrNull { it.date == java.time.LocalDate.now().toString() } ?: Day(java.time.LocalDate.now().toString())
