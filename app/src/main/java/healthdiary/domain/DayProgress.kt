package healthdiary.domain

data class DayProgress(
    val challenge: Challenge,
    val streak: Int,
    val scoreDelta: Int?,
    val lastWeightKg: Float,
)
