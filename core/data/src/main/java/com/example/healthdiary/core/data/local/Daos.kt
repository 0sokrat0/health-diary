package com.example.healthdiary.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.healthdiary.core.domain.model.Day
import com.example.healthdiary.core.domain.model.Intake
import com.example.healthdiary.core.domain.model.Medicine
import kotlinx.coroutines.flow.Flow

@Dao
interface DayDao {
    @Query("SELECT * FROM day ORDER BY date DESC LIMIT 7") fun lastWeek(): Flow<List<Day>>

    @Query("SELECT * FROM day ORDER BY date DESC") fun all(): Flow<List<Day>>

    @Query("SELECT * FROM day WHERE date = :date") suspend fun find(date: String): Day?

    @Upsert suspend fun save(day: Day)
}

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicine ORDER BY time") fun all(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicine ORDER BY time") suspend fun allOnce(): List<Medicine>

    @Insert suspend fun add(medicine: Medicine): Long

    @Query("DELETE FROM medicine WHERE id = :id") suspend fun delete(id: Long)

    @Query("DELETE FROM intake WHERE medicineId = :id") suspend fun deleteIntakes(id: Long)

    @Query("SELECT medicineId FROM intake WHERE date = :date")
    fun takenOn(date: String): Flow<List<Long>>

    @Query("SELECT * FROM intake WHERE date >= :from")
    suspend fun intakesSince(from: String): List<Intake>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun markTaken(intake: Intake)

    @Query("DELETE FROM intake WHERE medicineId = :id AND date = :date")
    suspend fun unmark(id: Long, date: String)
}
