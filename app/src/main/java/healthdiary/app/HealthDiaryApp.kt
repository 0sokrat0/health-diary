package healthdiary.app

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import healthdiary.data.HealthRepositoryImpl
import healthdiary.data.remote.OpenRouterClient
import healthdiary.domain.CoachUseCase
import healthdiary.domain.DiaryUseCase
import healthdiary.domain.MedicineUseCase
import healthdiary.domain.ProfileUseCase
import healthdiary.ui.notifications.WorkManagerReminders

class HealthDiaryApp : Application() {
    private val repo by lazy { HealthRepositoryImpl(this) }
    private val ai = OpenRouterClient()

    val diary by lazy { DiaryUseCase(repo) }
    val medicines by lazy { MedicineUseCase(repo, WorkManagerReminders(this)) }
    val profile by lazy { ProfileUseCase(repo) }
    val coach by lazy { CoachUseCase(repo, ai) }
}

val Context.graph: HealthDiaryApp
    get() = applicationContext as HealthDiaryApp

fun CreationExtras.graph(): HealthDiaryApp = this[APPLICATION_KEY] as HealthDiaryApp

fun CreationExtras.application(): Application = this[APPLICATION_KEY] as Application
