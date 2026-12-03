package com.latsudev.gearlog.ui.screens.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.latsudev.gearlog.data.repository.FakeEquipmentRepositoryImpl
import com.latsudev.gearlog.domain.model.Equipment
import com.latsudev.gearlog.domain.model.EquipmentCategory
import com.latsudev.gearlog.domain.model.EquipmentCondition
import com.latsudev.gearlog.domain.model.EquipmentStatus
import com.latsudev.gearlog.domain.repository.EquipmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: EquipmentRepository = FakeEquipmentRepositoryImpl.Instance
) : ViewModel() {

    private val equipmentId: String? = savedStateHandle["equipmentId"]

    var name = MutableStateFlow("")
    var category = MutableStateFlow(EquipmentCategory.LAPTOP)
    var inventoryNumber = MutableStateFlow("")
    var serialNumber = MutableStateFlow("")
    var condition = MutableStateFlow(EquipmentCondition.EXCELLENT)
    var location = MutableStateFlow("")
    var purchaseDate = MutableStateFlow("2025-01-01")
    var notes = MutableStateFlow("")

    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    init {
        if (!equipmentId.isNullOrBlank()) {
            _isEditMode.value = true
            viewModelScope.launch {
                repository.getEquipmentById(equipmentId)?.let { eq ->
                    name.value = eq.name
                    category.value = eq.category
                    inventoryNumber.value = eq.inventoryNumber
                    serialNumber.value = eq.serialNumber
                    condition.value = eq.condition
                    location.value = eq.location
                    purchaseDate.value = eq.purchaseDate
                    notes.value = eq.notes ?: ""
                }
            }
        }
    }

    fun saveEquipment(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val equipment = Equipment(
                id = equipmentId ?: "",
                name = name.value.ifBlank { "Без названия" },
                category = category.value,
                inventoryNumber = inventoryNumber.value.ifBlank { "INV-00000" },
                serialNumber = serialNumber.value.ifBlank { "N/A" },
                condition = condition.value,
                status = EquipmentStatus.AVAILABLE,
                location = location.value.ifBlank { "Склад" },
                responsiblePerson = null,
                purchaseDate = purchaseDate.value,
                notes = notes.value.ifBlank { null }
            )

            if (_isEditMode.value && !equipmentId.isNullOrBlank()) {
                repository.updateEquipment(equipment)
            } else {
                repository.addEquipment(equipment)
            }
            onSuccess()
        }
    }
}
