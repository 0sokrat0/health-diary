package com.example.healthdiary.feature.medicines

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthdiary.core.data.HealthRepository
import com.example.healthdiary.core.data.Medicine
import com.example.healthdiary.core.notifications.NotificationScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Лекарство и отметка, принято ли оно сегодня. */
data class MedicineRow(val medicine: Medicine, val taken: Boolean)

/** Данные экрана лекарств: список, отметки приёма и расписание напоминаний. */
class MedicinesViewModel(private val app: Application) : AndroidViewModel(app) {
    private val repository = HealthRepository.get(app)

    val rows = combine(repository.medicineList, repository.takenToday) { medicines, taken ->
        medicines.map { MedicineRow(it, it.id in taken) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun add(name: String, time: String) {
        viewModelScope.launch { NotificationScheduler.scheduleMedicine(app, repository.addMedicine(name, time)) }
    }

    fun delete(medicine: Medicine) {
        viewModelScope.launch {
            NotificationScheduler.cancelMedicine(app, medicine.id)
            repository.deleteMedicine(medicine.id)
        }
    }

    fun setTaken(medicine: Medicine, taken: Boolean) {
        viewModelScope.launch { repository.setTaken(medicine.id, taken) }
    }
}
