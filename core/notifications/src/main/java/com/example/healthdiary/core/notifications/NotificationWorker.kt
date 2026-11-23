package com.example.healthdiary.core.notifications

import android.app.Application
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.healthdiary.core.data.repository.AppGraph
import com.example.healthdiary.core.domain.model.NotificationKind
import com.example.healthdiary.core.domain.repository.HealthRepository

class NotificationWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val kind = NotificationKind.valueOf(inputData.getString(KIND) ?: return Result.failure())
        val graph = AppGraph.get(applicationContext as Application)
        graph.collectHealthData()
        if (kind == NotificationKind.MEDICINE) return remindMedicine(graph.repository)
        textFor(kind, graph)?.let { Notifier.show(applicationContext, kind, it) }
        return Result.success()
    }

    private suspend fun remindMedicine(repository: HealthRepository): Result {
        val id = inputData.getLong(MEDICINE_ID, -1)
        val name = inputData.getString(MEDICINE_NAME) ?: return Result.failure()
        if (!repository.isTakenToday(id)) {
            Notifier.show(applicationContext, NotificationKind.MEDICINE, name, id.toInt())
        }
        return Result.success()
    }

    companion object {
        const val KIND = "kind"
        const val MEDICINE_ID = "medicine_id"
        const val MEDICINE_NAME = "medicine_name"
    }
}
