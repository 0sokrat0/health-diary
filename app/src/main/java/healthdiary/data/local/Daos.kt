package healthdiary.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DayDao {
    @Query("SELECT * FROM day ORDER BY date DESC LIMIT 7") fun lastWeek(): Flow<List<DayEntity>>

    @Query("SELECT * FROM day ORDER BY date DESC") fun all(): Flow<List<DayEntity>>

    @Query("SELECT * FROM day WHERE date = :date") suspend fun find(date: String): DayEntity?

    @Upsert suspend fun save(day: DayEntity)
}

@Dao
abstract class MedicineDao {
    @Query("SELECT * FROM medicine ORDER BY time") abstract fun all(): Flow<List<MedicineEntity>>

    @Query("SELECT * FROM medicine ORDER BY time")
    abstract suspend fun allOnce(): List<MedicineEntity>

    @Insert abstract suspend fun add(medicine: MedicineEntity): Long

    @Query("DELETE FROM medicine WHERE id = :id") abstract suspend fun delete(id: Long)

    @Query("DELETE FROM intake WHERE medicineId = :id") abstract suspend fun deleteIntakes(id: Long)

    @Transaction
    open suspend fun deleteWithIntakes(id: Long) {
        deleteIntakes(id)
        delete(id)
    }

    @Query("SELECT medicineId FROM intake WHERE date = :date")
    abstract fun takenOn(date: String): Flow<List<Long>>

    @Query("SELECT * FROM intake WHERE date >= :from")
    abstract suspend fun intakesSince(from: String): List<IntakeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun markTaken(intake: IntakeEntity)

    @Query("DELETE FROM intake WHERE medicineId = :id AND date = :date")
    abstract suspend fun unmark(id: Long, date: String)
}
