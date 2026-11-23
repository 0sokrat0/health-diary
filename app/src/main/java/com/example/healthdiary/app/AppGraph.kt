package com.example.healthdiary.app

import android.app.Application
import com.example.healthdiary.repo.persistent.HealthRepositoryImpl
import com.example.healthdiary.repo.webapi.OpenRouterClient
import com.example.healthdiary.usecase.AddMedicine
import com.example.healthdiary.usecase.AiAdvisor
import com.example.healthdiary.usecase.ChangeToday
import com.example.healthdiary.usecase.CollectHealthData
import com.example.healthdiary.usecase.CreateReport
import com.example.healthdiary.usecase.DeleteMedicine
import com.example.healthdiary.usecase.FinishOnboarding
import com.example.healthdiary.usecase.GetCorrelationInsight
import com.example.healthdiary.usecase.GetTodayInsight
import com.example.healthdiary.usecase.GetWeekInsight
import com.example.healthdiary.usecase.HealthConnectPrompt
import com.example.healthdiary.usecase.HealthRepository
import com.example.healthdiary.usecase.ListMedicines
import com.example.healthdiary.usecase.ObserveChallenge
import com.example.healthdiary.usecase.ObserveHeight
import com.example.healthdiary.usecase.ObserveHistory
import com.example.healthdiary.usecase.ObserveInsight
import com.example.healthdiary.usecase.ObserveLastWeight
import com.example.healthdiary.usecase.ObserveMedicineRows
import com.example.healthdiary.usecase.ObserveOnboarded
import com.example.healthdiary.usecase.ObserveScoreDelta
import com.example.healthdiary.usecase.ObserveStreak
import com.example.healthdiary.usecase.ObserveToday
import com.example.healthdiary.usecase.ObserveWeek
import com.example.healthdiary.usecase.SaveDay
import com.example.healthdiary.usecase.SaveHeight
import com.example.healthdiary.usecase.SendChatMessage
import com.example.healthdiary.usecase.SetMedicineTaken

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
    val sendChatMessage = SendChatMessage(repository, advisor)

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
