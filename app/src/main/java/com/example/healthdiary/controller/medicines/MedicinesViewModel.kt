package com.example.healthdiary.controller.medicines

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.healthdiary.app.application
import com.example.healthdiary.app.graph
import com.example.healthdiary.controller.notifications.NotificationScheduler
import com.example.healthdiary.entity.Medicine
import com.example.healthdiary.usecase.MedicineUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MedicinesViewModel(
    private val app: Application,
    private val medicines: MedicineUseCase,
) : ViewModel() {
    val rows = medicines.observeRows().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun add(name: String, time: String) {
        viewModelScope.launch {
            NotificationScheduler.scheduleMedicine(app, medicines.add(name, time))
        }
    }

    fun delete(medicine: Medicine) {
        viewModelScope.launch {
            NotificationScheduler.cancelMedicine(app, medicine.id)
            medicines.delete(medicine.id)
        }
    }

    fun setTaken(medicine: Medicine, taken: Boolean) {
        viewModelScope.launch { medicines.setTaken(medicine.id, taken) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { MedicinesViewModel(application(), graph().medicines) }
        }
    }
}
