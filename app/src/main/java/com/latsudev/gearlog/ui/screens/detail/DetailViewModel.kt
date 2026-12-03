package com.latsudev.gearlog.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.latsudev.gearlog.data.repository.FakeEquipmentRepositoryImpl
import com.latsudev.gearlog.domain.model.Equipment
import com.latsudev.gearlog.domain.repository.EquipmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: EquipmentRepository = FakeEquipmentRepositoryImpl.Instance
) : ViewModel() {

    private val equipmentId: String = checkNotNull(savedStateHandle["equipmentId"])

    private val _equipment = MutableStateFlow<Equipment?>(null)
    val equipment: StateFlow<Equipment?> = _equipment.asStateFlow()

    init {
        loadEquipment()
    }

    fun loadEquipment() {
        viewModelScope.launch {
            _equipment.value = repository.getEquipmentById(equipmentId)
        }
    }

    fun deleteEquipment(onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.deleteEquipment(equipmentId)
            onSuccess()
        }
    }
}
