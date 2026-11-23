package com.example.healthdiary.app

import android.app.Application
import com.example.healthdiary.repo.persistent.HealthRepositoryImpl
import com.example.healthdiary.repo.webapi.OpenRouterClient
import com.example.healthdiary.usecase.CoachUseCase
import com.example.healthdiary.usecase.DiaryUseCase
import com.example.healthdiary.usecase.MedicineUseCase
import com.example.healthdiary.usecase.ProfileUseCase

class AppGraph(app: Application) {
    private val repo = HealthRepositoryImpl(app)
    private val ai = OpenRouterClient()

    val diary = DiaryUseCase(repo)
    val medicines = MedicineUseCase(repo)
    val profile = ProfileUseCase(repo)
    val coach = CoachUseCase(repo, ai)
}
