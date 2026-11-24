package healthdiary.domain.usecase

import healthdiary.data.DiaryRepository
import healthdiary.data.MedicineRepository
import healthdiary.data.ProfileRepository
import healthdiary.data.ReportRepository
import healthdiary.data.currentDate
import healthdiary.data.model.Day
import healthdiary.data.model.WATER_GOAL_ML
import healthdiary.data.model.todayOrEmpty
import healthdiary.data.model.yesterdayOrNull
import healthdiary.data.todayDate
import healthdiary.domain.DayProgress
import healthdiary.domain.TodayEntry
import healthdiary.domain.WeekSummary
import healthdiary.domain.adviceFor
import healthdiary.domain.challengeFor
import healthdiary.domain.dayStreak
import healthdiary.domain.healthScore
import healthdiary.domain.lastDays
import healthdiary.domain.lastWeightKg
import healthdiary.domain.today
import healthdiary.domain.week
import healthdiary.domain.weekReport
import healthdiary.domain.with
import healthdiary.domain.withEdits
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

private const val REPORT_DAYS = 30

class ObserveTodayUseCase(private val diary: DiaryRepository) {
    operator fun invoke(): Flow<Day> =
        combine(diary.recentDays, currentDate()) { days, _ -> days.todayOrEmpty() }
}

class ObserveWeekSummaryUseCase(private val diary: DiaryRepository) {
    operator fun invoke(): Flow<WeekSummary> =
        diary.recentDays.map { recent ->
            val days = recent.reversed()
            WeekSummary(
                days = days,
                scoreByDate = days.associate { it.date to healthScore(it).toFloat() },
                report = weekReport(days),
            )
        }
}

class ObserveHistoryUseCase(private val diary: DiaryRepository) {
    operator fun invoke(): Flow<List<Day>> = diary.history
}

class ObserveDayProgressUseCase(private val diary: DiaryRepository) {
    operator fun invoke(): Flow<DayProgress> =
        combine(diary.recentDays, diary.history, currentDate()) { week, history, _ ->
            val today = week.todayOrEmpty()
            DayProgress(
                challenge = challengeFor(today),
                streak = dayStreak(history),
                scoreDelta = week.yesterdayOrNull()?.let { healthScore(today) - healthScore(it) },
                lastWeightKg = history.lastWeightKg(),
                score = healthScore(today),
                advice = adviceFor(today),
            )
        }
}

class RecordTodayEntryUseCase(private val diary: DiaryRepository) {
    /** Возвращает новый итог воды за день, если этой записью достигнута дневная норма. */
    suspend operator fun invoke(entry: TodayEntry): Int? {
        var before = 0
        var after = 0
        diary.changeDay(todayDate()) {
            before = it.waterMl
            it.with(entry).also { updated -> after = updated.waterMl }
        }
        return after.takeIf { before < WATER_GOAL_ML && after >= WATER_GOAL_ML }
    }
}

class SaveDayUseCase(private val diary: DiaryRepository) {
    suspend operator fun invoke(original: Day, edited: Day) =
        diary.changeDay(edited.date) { it.withEdits(original, edited) }
}

class CollectHealthUseCase(private val diary: DiaryRepository) {
    suspend operator fun invoke() = diary.collectHealth()
}

class CreateReportUseCase(
    private val diary: DiaryRepository,
    private val medicines: MedicineRepository,
    private val profile: ProfileRepository,
    private val reports: ReportRepository,
) {
    suspend operator fun invoke(): File =
        reports.create(
            days = diary.lastDays(REPORT_DAYS),
            medicines = medicines.all(),
            intakes = medicines.intakes(REPORT_DAYS),
            heightCm = profile.heightCm.value,
        )
}
