package healthdiary.app

import android.content.Context
import androidx.room.Room
import healthdiary.data.AiRepository
import healthdiary.data.DiaryRepository
import healthdiary.data.InsightRepository
import healthdiary.data.MedicineRepository
import healthdiary.data.ProfileRepository
import healthdiary.data.ReportRepository
import healthdiary.data.device.HealthConnectDataSource
import healthdiary.data.device.StepCounterDataSource
import healthdiary.data.local.AppDatabase
import healthdiary.data.local.MIGRATION_1_2
import healthdiary.data.local.MIGRATION_2_3
import healthdiary.data.local.PreferencesDataSource
import healthdiary.data.remote.AiRemoteDataSource
import healthdiary.domain.MedicineReminders
import healthdiary.ui.notifications.WorkManagerReminders
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database =
        Room.databaseBuilder(appContext, AppDatabase::class.java, "health.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
    private val preferences = PreferencesDataSource(appContext)
    private val healthConnect = HealthConnectDataSource(appContext)

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val diary =
        DiaryRepository(
            database.dayDao(),
            preferences,
            StepCounterDataSource(appContext),
            healthConnect,
        )
    val medicines = MedicineRepository(database.medicineDao())
    val profile = ProfileRepository(preferences, healthConnect)
    val insights = InsightRepository(preferences)
    val ai = AiRepository(AiRemoteDataSource())
    val reports = ReportRepository(appContext)
    val reminders: MedicineReminders = WorkManagerReminders(appContext)
}
