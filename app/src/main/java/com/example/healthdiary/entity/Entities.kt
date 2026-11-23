package com.example.healthdiary.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "day")
data class Day(
    @PrimaryKey val date: String,
    val waterMl: Int = 0,
    val sleepHours: Float = 0f,
    val mood: Int = 0,
    val steps: Int = 0,
    val coffee: Int = 0,
    val pulse: Int = 0,
    val workoutMin: Int = 0,
    val weightKg: Float = 0f,
    val symptoms: String = "",
    val note: String = "",
)

@Entity(tableName = "medicine")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val time: String,
)

@Entity(tableName = "intake", primaryKeys = ["medicineId", "date"])
data class Intake(val medicineId: Long, val date: String)

fun List<Day>.todayOrEmpty(): Day = firstOrNull { it.date == todayDate() } ?: Day(todayDate())

fun List<Day>.yesterdayOrNull(): Day? = firstOrNull { it.date == yesterdayDate() }
