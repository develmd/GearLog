package com.latsudev.gearlog.ui.screens.issue

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.latsudev.gearlog.data.repository.FakeEquipmentRepositoryImpl
import com.latsudev.gearlog.domain.model.Equipment
import com.latsudev.gearlog.domain.model.EquipmentStatus
import com.latsudev.gearlog.domain.repository.EquipmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class IssueViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: EquipmentRepository = FakeEquipmentRepositoryImpl.Instance
) : ViewModel() {

    private val equipmentId: String = checkNotNull(savedStateHandle["equipmentId"])

    private val _equipment = MutableStateFlow<Equipment?>(null)
    val equipment: StateFlow<Equipment?> = _equipment.asStateFlow()

    var recipient = MutableStateFlow("")
    var notes = MutableStateFlow("")

    init {
        viewModelScope.launch {
            _equipment.value = repository.getEquipmentById(equipmentId)
        }
    }

    fun performAction(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val eq = _equipment.value ?: return@launch
            if (eq.status == EquipmentStatus.ISSUED) {
                repository.returnEquipment(equipmentId, notes.value.ifBlank { null })
            } else {
                repository.issueEquipment(
                    equipmentId = equipmentId,
                    recipient = recipient.value.ifBlank { "Сотрудник / Студент" },
                    notes = notes.value.ifBlank { null }
                )
            }
            onSuccess()
        }
    }
}
