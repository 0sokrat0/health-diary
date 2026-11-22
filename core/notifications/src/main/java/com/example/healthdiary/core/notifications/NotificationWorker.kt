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
        repository.collectHealth(applicationContext)
        if (kind == NotificationKind.MEDICINE) return remindMedicine(repository)
        textFor(kind, repository)?.let { Notifier.show(applicationContext, kind, it) }
        return Result.success()
    }

    /** Напоминает о лекарстве, если сегодня оно ещё не отмечено как принятое. */
    private suspend fun remindMedicine(repository: HealthRepository): Result {
        val id = inputData.getLong(MEDICINE_ID, -1)
        val name = inputData.getString(MEDICINE_NAME) ?: return Result.failure()
        if (!repository.isTakenToday(id)) Notifier.show(applicationContext, NotificationKind.MEDICINE, name, id.toInt())
        return Result.success()
    }

    companion object {
        const val KIND = "kind"
        const val MEDICINE_ID = "medicine_id"
        const val MEDICINE_NAME = "medicine_name"
    }
}
