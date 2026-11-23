package com.example.healthdiary

import android.app.Application
import com.example.healthdiary.data.remote.OpenRouterClient
import com.example.healthdiary.data.repository.HealthRepositoryImpl
import com.example.healthdiary.domain.repository.AiAdvisor
import com.example.healthdiary.domain.repository.HealthRepository
import com.example.healthdiary.domain.usecase.AddMedicine
import com.example.healthdiary.domain.usecase.ChangeToday
import com.example.healthdiary.domain.usecase.CollectHealthData
import com.example.healthdiary.domain.usecase.CreateReport
import com.example.healthdiary.domain.usecase.DeleteMedicine
import com.example.healthdiary.domain.usecase.FinishOnboarding
import com.example.healthdiary.domain.usecase.GetCorrelationInsight
import com.example.healthdiary.domain.usecase.GetTodayInsight
import com.example.healthdiary.domain.usecase.GetWeekInsight
import com.example.healthdiary.domain.usecase.HealthConnectPrompt
import com.example.healthdiary.domain.usecase.ListMedicines
import com.example.healthdiary.domain.usecase.ObserveChallenge
import com.example.healthdiary.domain.usecase.ObserveHeight
import com.example.healthdiary.domain.usecase.ObserveHistory
import com.example.healthdiary.domain.usecase.ObserveInsight
import com.example.healthdiary.domain.usecase.ObserveLastWeight
import com.example.healthdiary.domain.usecase.ObserveMedicineRows
import com.example.healthdiary.domain.usecase.ObserveOnboarded
import com.example.healthdiary.domain.usecase.ObserveScoreDelta
import com.example.healthdiary.domain.usecase.ObserveStreak
import com.example.healthdiary.domain.usecase.ObserveToday
import com.example.healthdiary.domain.usecase.ObserveWeek
import com.example.healthdiary.domain.usecase.SaveDay
import com.example.healthdiary.domain.usecase.SaveHeight
import com.example.healthdiary.domain.usecase.SendChatMessage
import com.example.healthdiary.domain.usecase.SetMedicineTaken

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
