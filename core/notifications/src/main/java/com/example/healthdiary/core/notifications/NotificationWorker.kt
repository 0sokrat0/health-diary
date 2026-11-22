package com.example.healthdiary.core.notifications

import android.app.Application
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.data.NotificationKind

/** Фоновая задача одного вида уведомлений: обновляет шаги и присылает уведомление, если есть что сказать. */
class NotificationWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val kind = NotificationKind.valueOf(inputData.getString(KIND) ?: return Result.failure())
        val repository = HealthRepository.get(applicationContext as Application)
        repository.collectSteps(applicationContext)
        textFor(kind, repository)?.let { Notifier.show(applicationContext, kind, it) }
        return Result.success()
    }

    companion object {
        const val KIND = "kind"
    }
}
