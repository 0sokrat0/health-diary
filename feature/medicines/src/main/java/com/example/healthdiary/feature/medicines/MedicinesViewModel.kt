package com.example.healthdiary.feature.medicines

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.repository.AppGraph
import com.example.healthdiary.core.domain.model.Medicine
import com.example.healthdiary.core.notifications.NotificationScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MedicinesViewModel(private val app: Application) : AndroidViewModel(app) {
    private val graph = AppGraph.get(app)

    val rows =
        graph.observeMedicineRows().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun add(name: String, time: String) {
        viewModelScope.launch {
            NotificationScheduler.scheduleMedicine(app, graph.addMedicine(name, time))
        }
    }

    fun delete(medicine: Medicine) {
        viewModelScope.launch {
            NotificationScheduler.cancelMedicine(app, medicine.id)
            graph.deleteMedicine(medicine.id)
        }
    }

    fun setTaken(medicine: Medicine, taken: Boolean) {
        viewModelScope.launch { graph.setMedicineTaken(medicine.id, taken) }
    }
}
