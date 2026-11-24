package healthdiary.ui.medicines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import healthdiary.app.container
import healthdiary.data.model.Medicine
import healthdiary.domain.usecase.AddMedicineUseCase
import healthdiary.domain.usecase.DeleteMedicineUseCase
import healthdiary.domain.usecase.ObserveMedicineRowsUseCase
import healthdiary.domain.usecase.SetMedicineTakenUseCase
import healthdiary.ui.common.stateInScreen
import kotlinx.coroutines.launch

class MedicinesViewModel(
    observeRows: ObserveMedicineRowsUseCase,
    private val addMedicine: AddMedicineUseCase,
    private val deleteMedicine: DeleteMedicineUseCase,
    private val setMedicineTaken: SetMedicineTakenUseCase,
) : ViewModel() {
    val rows = observeRows().stateInScreen(viewModelScope, emptyList())

    fun add(name: String, time: String) {
        viewModelScope.launch { addMedicine(name, time) }
    }

    fun delete(medicine: Medicine) {
        viewModelScope.launch { deleteMedicine(medicine.id) }
    }

    fun setTaken(medicine: Medicine, taken: Boolean) {
        viewModelScope.launch { setMedicineTaken(medicine.id, taken) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = container()
                MedicinesViewModel(
                    ObserveMedicineRowsUseCase(container.medicines),
                    AddMedicineUseCase(container.medicines, container.reminders),
                    DeleteMedicineUseCase(container.medicines, container.reminders),
                    SetMedicineTakenUseCase(container.medicines),
                )
            }
        }
    }
}
