package com.example.healthdiary.controller.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.healthdiary.app.graph
import com.example.healthdiary.entity.NotificationKind
import com.example.healthdiary.entity.WATER_GOAL_ML
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val type = ActionType.valueOf(intent.getStringExtra(TYPE) ?: return)
        val value = intent.getIntExtra(VALUE, 0)
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                handle(context, type, value)
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun handle(context: Context, type: ActionType, value: Int) {
        val diary = context.graph.diary
        val before = diary.today().waterMl
        when (type) {
            ActionType.WATER -> diary.changeToday { it.copy(waterMl = it.waterMl + value) }
            ActionType.MOOD -> diary.changeToday { it.copy(mood = value) }
            ActionType.MEDICINE -> context.graph.medicines.setTaken(value.toLong(), true)
        }
        Notifier.cancel(context, type.kind, if (type == ActionType.MEDICINE) value else 0)
        if (type == ActionType.WATER && crossedWaterGoal(before, value)) {
            val text = "Вы выпили ${before + value} мл: дневная норма $WATER_GOAL_ML мл выполнена."
            Notifier.show(context, NotificationKind.GOAL, text)
        }
    }

    private fun crossedWaterGoal(before: Int, added: Int) =
        before < WATER_GOAL_ML && before + added >= WATER_GOAL_ML

    companion object {
        const val TYPE = "type"
        const val VALUE = "value"
    }
}
