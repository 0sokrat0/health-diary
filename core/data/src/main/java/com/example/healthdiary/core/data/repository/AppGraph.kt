package com.example.healthdiary.core.data.repository

import android.app.Application
import com.example.healthdiary.core.data.remote.OpenRouterClient
import com.example.healthdiary.core.domain.repository.AiAdvisor
import com.example.healthdiary.core.domain.repository.HealthRepository
import com.example.healthdiary.core.domain.usecase.AddMedicine
import com.example.healthdiary.core.domain.usecase.ChangeToday
import com.example.healthdiary.core.domain.usecase.CollectHealthData
import com.example.healthdiary.core.domain.usecase.CreateReport
import com.example.healthdiary.core.domain.usecase.DeleteMedicine
import com.example.healthdiary.core.domain.usecase.FinishOnboarding
import com.example.healthdiary.core.domain.usecase.GetCorrelationInsight
import com.example.healthdiary.core.domain.usecase.GetTodayInsight
import com.example.healthdiary.core.domain.usecase.GetWeekInsight
import com.example.healthdiary.core.domain.usecase.HealthConnectPrompt
import com.example.healthdiary.core.domain.usecase.ListMedicines
import com.example.healthdiary.core.domain.usecase.ObserveChallenge
import com.example.healthdiary.core.domain.usecase.ObserveHeight
import com.example.healthdiary.core.domain.usecase.ObserveHistory
import com.example.healthdiary.core.domain.usecase.ObserveInsight
import com.example.healthdiary.core.domain.usecase.ObserveLastWeight
import com.example.healthdiary.core.domain.usecase.ObserveMedicineRows
import com.example.healthdiary.core.domain.usecase.ObserveOnboarded
import com.example.healthdiary.core.domain.usecase.ObserveScoreDelta
import com.example.healthdiary.core.domain.usecase.ObserveStreak
import com.example.healthdiary.core.domain.usecase.ObserveToday
import com.example.healthdiary.core.domain.usecase.ObserveWeek
import com.example.healthdiary.core.domain.usecase.SaveDay
import com.example.healthdiary.core.domain.usecase.SaveHeight
import com.example.healthdiary.core.domain.usecase.SetMedicineTaken

class AppGraph private constructor(app: Application) {
    val repository: HealthRepository = HealthRepositoryImpl(app)
    val advisor: AiAdvisor = OpenRouterClient()

    val observeToday = ObserveToday(repository)
    val changeToday = ChangeToday(repository)
    val observeScoreDelta = ObserveScoreDelta(repository)
    val observeChallenge = ObserveChallenge(observeToday)
    val observeStreak = ObserveStreak(repository)
    val observeLastWeight = ObserveLastWeight(repository)
    val observeHeight = ObserveHeight(repository)
    val saveHeight = SaveHeight(repository)
    val observeInsight = ObserveInsight(repository)
    val getTodayInsight = GetTodayInsight(repository, advisor)

    val observeWeek = ObserveWeek(repository)
    val getWeekInsight = GetWeekInsight(repository, advisor)
    val getCorrelationInsight = GetCorrelationInsight(repository, advisor)
    val createReport = CreateReport(repository)

    val observeHistory = ObserveHistory(repository)
    val saveDay = SaveDay(repository)

    val observeMedicineRows = ObserveMedicineRows(repository)
    val listMedicines = ListMedicines(repository)
    val addMedicine = AddMedicine(repository)
    val deleteMedicine = DeleteMedicine(repository)
    val setMedicineTaken = SetMedicineTaken(repository)

    val observeOnboarded = ObserveOnboarded(repository)
    val finishOnboarding = FinishOnboarding(repository)
    val collectHealthData = CollectHealthData(repository)
    val healthConnectPrompt = HealthConnectPrompt(repository)

    companion object {
        @Volatile private var instance: AppGraph? = null

        fun get(app: Application): AppGraph =
            instance ?: synchronized(this) { instance ?: AppGraph(app).also { instance = it } }
    }
}
