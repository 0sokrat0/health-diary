package healthdiary.domain

import healthdiary.data.model.Day

data class DayProgress(
    val challenge: Challenge,
    val streak: Int,
    val scoreDelta: Int?,
    val lastWeightKg: Float,
    val score: Int,
    val advice: List<String>,
)

data class WeekSummary(
    val days: List<healthdiary.data.model.Day>,
    val scoreByDate: Map<String, Float>,
    val report: String,
)
