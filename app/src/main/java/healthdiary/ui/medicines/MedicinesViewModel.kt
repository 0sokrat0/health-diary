package healthdiary.ui.medicines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.graph
import healthdiary.domain.Medicine
import healthdiary.domain.MedicineUseCase
import healthdiary.ui.common.stateInScreen
import kotlinx.coroutines.launch

class MedicinesViewModel(private val medicines: MedicineUseCase) : ViewModel() {
    val rows = medicines.observeRows().stateInScreen(viewModelScope, emptyList())

    fun add(name: String, time: String) {
        viewModelScope.launch { medicines.add(name, time) }
    }

    fun delete(medicine: Medicine) {
        viewModelScope.launch { medicines.delete(medicine.id) }
    }

    fun setTaken(medicine: Medicine, taken: Boolean) {
        viewModelScope.launch { medicines.setTaken(medicine.id, taken) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { MedicinesViewModel(graph().medicines) }
        }
    }
}
