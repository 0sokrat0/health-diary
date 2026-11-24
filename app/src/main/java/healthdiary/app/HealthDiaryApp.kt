package healthdiary.app

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import healthdiary.ui.notifications.NotificationScheduler
import kotlinx.coroutines.launch

class HealthDiaryApp : Application() {
    val container by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationScheduler.scheduleAll(this)
        container.applicationScope.launch {
            container.medicines.restoreReminders()
        }
    }
}

val Context.container: AppContainer
    get() = (applicationContext as HealthDiaryApp).container

fun CreationExtras.container(): AppContainer = (this[APPLICATION_KEY] as HealthDiaryApp).container
