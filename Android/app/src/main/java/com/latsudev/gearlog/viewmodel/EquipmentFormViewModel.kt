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

class EquipmentFormViewModel(
    private val equipmentId: Long?,
    private val repository: GearLogRepository
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _inventoryNumber = MutableStateFlow("")
    val inventoryNumber: StateFlow<String> = _inventoryNumber.asStateFlow()

    private val _category = MutableStateFlow(EquipmentEntity.CATEGORY_LAPTOP)
    val category: StateFlow<String> = _category.asStateFlow()

    private val _condition = MutableStateFlow(EquipmentEntity.CONDITION_GOOD)
    val condition: StateFlow<String> = _condition.asStateFlow()

    private val _status = MutableStateFlow(EquipmentEntity.STATUS_AVAILABLE)
    val status: StateFlow<String> = _status.asStateFlow()

    private val _photoUri = MutableStateFlow<String?>(null)
    val photoUri: StateFlow<String?> = _photoUri.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()

    val isEditing: Boolean = equipmentId != null && equipmentId > 0

    init {
        if (isEditing && equipmentId != null) {
            viewModelScope.launch {
                val equipment = repository.getEquipmentByIdDirect(equipmentId)
                if (equipment != null) {
                    _name.value = equipment.name
                    _inventoryNumber.value = equipment.inventoryNumber
                    _category.value = equipment.category
                    _condition.value = equipment.condition
                    _status.value = equipment.status
                    _photoUri.value = equipment.photoUri
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _name.value = value
        _errorMessage.value = null
    }

    fun onInventoryNumberChange(value: String) {
        _inventoryNumber.value = value
        _errorMessage.value = null
    }

    fun onCategoryChange(value: String) {
        _category.value = value
    }

    fun onConditionChange(value: String) {
        _condition.value = value
    }

    fun onPhotoUriSelected(uriString: String?) {
        _photoUri.value = uriString
    }

    fun saveEquipment() {
        val currentName = _name.value.trim()
        val currentInventory = _inventoryNumber.value.trim()

        if (currentName.isBlank()) {
            _errorMessage.value = "Заполните название оборудования"
            return
        }

        if (currentInventory.isBlank()) {
            _errorMessage.value = "Заполните инвентарный номер"
            return
        }

        if (_isSubmitting.value) return
        _isSubmitting.value = true

        viewModelScope.launch {
            try {
                val equipment = EquipmentEntity(
                    id = equipmentId ?: 0L,
                    name = currentName,
                    inventoryNumber = currentInventory,
                    category = _category.value,
                    condition = _condition.value,
                    status = _status.value,
                    photoUri = _photoUri.value
                )

                repository.saveEquipment(equipment)
                _isSaved.value = true
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Ошибка сохранения"
                _isSubmitting.value = false
            }
        }
    }

    class Factory(
        private val equipmentId: Long?,
        private val repository: GearLogRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EquipmentFormViewModel(equipmentId, repository) as T
        }
    }
}
