package com.latsudev.gearlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.latsudev.gearlog.data.entity.EquipmentEntity
import com.latsudev.gearlog.data.entity.OperationEntity
import com.latsudev.gearlog.data.repository.GearLogRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    object Loading : DetailUiState
    data class Success(
        val equipment: EquipmentEntity,
        val operations: List<OperationEntity>
    ) : DetailUiState
    object NotFound : DetailUiState
}

class DetailViewModel(
    private val equipmentId: Long,
    private val repository: GearLogRepository
) : ViewModel() {

    val uiState: StateFlow<DetailUiState> = combine(
        repository.getEquipmentById(equipmentId),
        repository.getOperationsForEquipment(equipmentId)
    ) { equipment, operations ->
        if (equipment == null) {
            DetailUiState.NotFound
        } else {
            DetailUiState.Success(equipment, operations)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DetailUiState.Loading
    )

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    private val _isDeleted = MutableStateFlow(false)
    val isDeleted: StateFlow<Boolean> = _isDeleted.asStateFlow()

    fun returnEquipment() {
        if (_isSubmitting.value) return

        _isSubmitting.value = true
        viewModelScope.launch {
            try {
                repository.returnEquipment(equipmentId)
                _userMessage.emit("Оборудование успешно возвращено")
            } catch (e: Exception) {
                _userMessage.emit(e.localizedMessage ?: "Ошибка при возврате оборудования")
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun deleteEquipment(equipment: EquipmentEntity) {
        if (_isSubmitting.value) return

        _isSubmitting.value = true
        viewModelScope.launch {
            try {
                repository.deleteEquipment(equipment)
                _isDeleted.value = true
            } catch (e: Exception) {
                _userMessage.emit(e.localizedMessage ?: "Ошибка при удалении оборудования")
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
            return DetailViewModel(equipmentId, repository) as T
        }
    }
}
