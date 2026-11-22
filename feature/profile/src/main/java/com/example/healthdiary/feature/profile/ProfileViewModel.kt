package com.example.healthdiary.feature.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.healthdiary.core.data.HealthRepository

class ProfileViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = HealthRepository.get(app)

    val weightKg = repository.weightKg

    fun changeWeight(delta: Int) = repository.changeWeight(delta)
}
