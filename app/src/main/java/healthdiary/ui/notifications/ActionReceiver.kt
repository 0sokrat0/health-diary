package healthdiary.ui.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import healthdiary.app.container
import healthdiary.data.model.WATER_GOAL_ML
import healthdiary.domain.NotificationKind
import healthdiary.domain.TodayEntry
import healthdiary.domain.usecase.RecordTodayEntryUseCase
import healthdiary.domain.usecase.SetMedicineTakenUseCase
import kotlinx.coroutines.launch

class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val type = ActionType.valueOf(intent.getStringExtra(TYPE) ?: return)
        val value = intent.getIntExtra(VALUE, 0)
        val pending = goAsync()
        context.container.applicationScope.launch {
            try {
                handle(context, type, value)
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun handle(context: Context, type: ActionType, value: Int) {
        val container = context.container
        val reachedWaterGoal =
            when (type) {
                ActionType.WATER ->
                    RecordTodayEntryUseCase(container.diary)(TodayEntry.Water(value))
                ActionType.MOOD -> {
                    RecordTodayEntryUseCase(container.diary)(TodayEntry.Mood(value))
                    null
                }
                ActionType.MEDICINE -> {
                    SetMedicineTakenUseCase(container.medicines)(value.toLong(), true)
                    null
                }
            }
        Notifier.cancel(context, type.kind, if (type == ActionType.MEDICINE) value else 0)
        reachedWaterGoal?.let {
            val text = "Вы выпили $it мл: дневная норма $WATER_GOAL_ML мл выполнена."
            Notifier.show(context, NotificationKind.GOAL, text)
        }
    }

    companion object {
        const val TYPE = "type"
        const val VALUE = "value"
    }
}
