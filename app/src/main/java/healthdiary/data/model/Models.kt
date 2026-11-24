package healthdiary.data.model

import healthdiary.data.todayDate
import healthdiary.data.yesterdayDate

data class Day(
    val date: String,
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

data class Medicine(val id: Long = 0, val name: String, val time: String)

data class Intake(val medicineId: Long, val date: String)

data class ChatMessage(val text: String, val fromUser: Boolean)

fun List<Day>.todayOrEmpty(): Day = firstOrNull { it.date == todayDate() } ?: Day(todayDate())

fun List<Day>.yesterdayOrNull(): Day? = firstOrNull { it.date == yesterdayDate() }
