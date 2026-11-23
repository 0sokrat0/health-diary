package com.example.healthdiary.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.healthdiary.core.domain.model.Day
import com.example.healthdiary.core.domain.model.Intake
import com.example.healthdiary.core.domain.model.Medicine

@Database(
    entities = [Day::class, Medicine::class, Intake::class],
    version = 3,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dayDao(): DayDao

    abstract fun medicineDao(): MedicineDao
}

val MIGRATION_1_2 =
    object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE day ADD COLUMN steps INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE day ADD COLUMN coffee INTEGER NOT NULL DEFAULT 0")
        }
    }

val MIGRATION_2_3 =
    object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE day ADD COLUMN pulse INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE day ADD COLUMN workoutMin INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE day ADD COLUMN weightKg REAL NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE day ADD COLUMN symptoms TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE day ADD COLUMN note TEXT NOT NULL DEFAULT ''")
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS medicine " +
                    "(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "name TEXT NOT NULL, time TEXT NOT NULL)"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS intake " +
                    "(medicineId INTEGER NOT NULL, date TEXT NOT NULL, " +
                    "PRIMARY KEY(medicineId, date))"
            )
        }
    }
