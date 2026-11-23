package com.example.healthdiary.core.notifications

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.healthdiary.core.data.repository.AppGraph
import com.example.healthdiary.core.domain.model.NotificationKind
import com.example.healthdiary.core.domain.rules.WATER_GOAL_ML
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(TYPE)
        val value = intent.getIntExtra(VALUE, 0)
        val kind = NotificationKind.valueOf(intent.getStringExtra(KIND) ?: return)
        val graph = AppGraph.get(context.applicationContext as Application)
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val before = graph.repository.today().waterMl
                when (type) {
                    WATER -> graph.changeToday { it.copy(waterMl = it.waterMl + value) }
                    MOOD -> graph.changeToday { it.copy(mood = value) }
                    MED -> graph.setMedicineTaken(value.toLong(), true)
                }
                Notifier.cancel(context, kind, if (type == MED) value else 0)
                val crossedGoal =
                    type == WATER && before < WATER_GOAL_ML && before + value >= WATER_GOAL_ML
                if (crossedGoal) {
                    Notifier.show(
                        context,
                        NotificationKind.GOAL,
                        "Вы выпили ${before + value} мл: " +
                            "дневная норма $WATER_GOAL_ML мл выполнена.",
                    )
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val TYPE = "type"
        const val VALUE = "value"
        const val KIND = "kind"
        const val WATER = "water"
        const val MOOD = "mood"
        const val MED = "med"
    }
}
