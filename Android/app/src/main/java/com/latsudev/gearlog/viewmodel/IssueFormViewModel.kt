package com.latsudev.gearlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.latsudev.gearlog.data.entity.EquipmentEntity
import com.latsudev.gearlog.data.repository.GearLogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class IssueFormViewModel(
    private val equipmentId: Long,
    private val repository: GearLogRepository
) : ViewModel() {

    private val _equipment = MutableStateFlow<EquipmentEntity?>(null)
    val equipment: StateFlow<EquipmentEntity?> = _equipment.asStateFlow()

    private val _recipient = MutableStateFlow("")
    val recipient: StateFlow<String> = _recipient.asStateFlow()

    private val _plannedReturnDateMs = MutableStateFlow(
        System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L
    )
    val plannedReturnDateMs: StateFlow<Long> = _plannedReturnDateMs.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isIssued = MutableStateFlow(false)
    val isIssued: StateFlow<Boolean> = _isIssued.asStateFlow()

    init {
        viewModelScope.launch {
            _equipment.value = repository.getEquipmentByIdDirect(equipmentId)
        }
    }

    fun onRecipientChange(value: String) {
        _recipient.value = value
        _errorMessage.value = null
    }

    fun onPlannedReturnDateChange(dateMs: Long) {
        _plannedReturnDateMs.value = dateMs
        _errorMessage.value = null
    }

    fun issueEquipment() {
        val currentRecipient = _recipient.value.trim()
        val currentPlannedDate = _plannedReturnDateMs.value

        if (currentRecipient.isBlank()) {
            _errorMessage.value = "Укажите получателя оборудования"
            return
        }

        if (currentPlannedDate <= System.currentTimeMillis()) {
            _errorMessage.value = "Плановая дата возврата должна быть в будущем"
            return
        }

        if (_isSubmitting.value) return
        _isSubmitting.value = true

        viewModelScope.launch {
            try {
                repository.issueEquipment(
                    equipmentId = equipmentId,
                    recipient = currentRecipient,
                    plannedReturnDate = currentPlannedDate
                )
                _isIssued.value = true
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Ошибка при оформлении выдачи"
                _isSubmitting.value = false
            }
        }
    }

    class Factory(
        private val equipmentId: Long,
        private val repository: GearLogRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return IssueFormViewModel(equipmentId, repository) as T
        }
    }
}
