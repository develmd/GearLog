package com.latsudev.gearlog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.latsudev.gearlog.GearLogApplication
import com.latsudev.gearlog.data.db.EquipmentEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class EquipmentFormViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as GearLogApplication).repository
    private var equipmentId: Long? = null

    val name = MutableStateFlow("")
    val inventoryNumber = MutableStateFlow("")
    val category = MutableStateFlow(EquipmentEntity.CATEGORY_LAPTOP)
    val condition = MutableStateFlow(EquipmentEntity.CONDITION_GOOD)
    val status = MutableStateFlow(EquipmentEntity.STATUS_AVAILABLE)
    val photoUri = MutableStateFlow<String?>(null)

    val isSubmitting = MutableStateFlow(false)
    val errorMessage = MutableStateFlow<String?>(null)
    val isSaved = MutableStateFlow(false)

    val isEditing: Boolean
        get() {
            val id = equipmentId
            return id != null && id > 0L
        }

    fun load(id: Long?) {
        if (id != null && id > 0L && equipmentId != id) {
            equipmentId = id
            viewModelScope.launch {
                val equipment = repository.getEquipmentByIdDirect(id)
                if (equipment != null) {
                    name.value = equipment.name
                    inventoryNumber.value = equipment.inventoryNumber
                    category.value = equipment.category
                    condition.value = equipment.condition
                    status.value = equipment.status
                    photoUri.value = equipment.photoUri
                }
            }
        }
    }

    fun onNameChange(value: String) {
        name.value = value
        errorMessage.value = null
    }

    fun onInventoryNumberChange(value: String) {
        inventoryNumber.value = value
        errorMessage.value = null
    }

    fun onCategoryChange(value: String) {
        category.value = value
    }

    fun onConditionChange(value: String) {
        condition.value = value
    }

    fun onPhotoUriSelected(uriString: String?) {
        photoUri.value = uriString
    }

    fun saveEquipment() {
        val currentName = name.value.trim()
        val currentInventory = inventoryNumber.value.trim()

        if (currentName.isBlank()) {
            errorMessage.value = "Заполните название оборудования"
            return
        }

        if (currentInventory.isBlank()) {
            errorMessage.value = "Заполните инвентарный номер"
            return
        }

        if (isSubmitting.value) return
        isSubmitting.value = true

        viewModelScope.launch {
            try {
                val currentId = equipmentId ?: 0L
                val equipment = EquipmentEntity(
                    id = currentId,
                    name = currentName,
                    inventoryNumber = currentInventory,
                    category = category.value,
                    condition = condition.value,
                    status = status.value,
                    photoUri = photoUri.value
                )

                repository.saveEquipment(equipment)
                isSaved.value = true
            } catch (e: Exception) {
                val message = e.localizedMessage ?: "Ошибка сохранения"
                errorMessage.value = message
                isSubmitting.value = false
            }
        }
    }
}

class IssueFormViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as GearLogApplication).repository
    private var equipmentId: Long = 0L

    val equipment = MutableStateFlow<EquipmentEntity?>(null)
    val recipient = MutableStateFlow("")
    val plannedReturnDateMs = MutableStateFlow(
        System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L
    )
    val isSubmitting = MutableStateFlow(false)
    val errorMessage = MutableStateFlow<String?>(null)
    val isIssued = MutableStateFlow(false)

    fun load(id: Long) {
        if (equipmentId != id) {
            equipmentId = id
            viewModelScope.launch {
                equipment.value = repository.getEquipmentByIdDirect(id)
            }
        }
    }

    fun onRecipientChange(value: String) {
        recipient.value = value
        errorMessage.value = null
    }

    fun onPlannedReturnDateChange(dateMs: Long) {
        plannedReturnDateMs.value = dateMs
        errorMessage.value = null
    }

    fun issueEquipment() {
        val currentRecipient = recipient.value.trim()
        val currentPlannedDate = plannedReturnDateMs.value

        if (currentRecipient.isBlank()) {
            errorMessage.value = "Укажите получателя оборудования"
            return
        }

        if (currentPlannedDate <= System.currentTimeMillis()) {
            errorMessage.value = "Плановая дата возврата должна быть в будущем"
            return
        }

        if (isSubmitting.value) return
        isSubmitting.value = true

        viewModelScope.launch {
            try {
                repository.issueEquipment(
                    equipmentId = equipmentId,
                    recipient = currentRecipient,
                    plannedReturnDate = currentPlannedDate
                )
                isIssued.value = true
            } catch (e: Exception) {
                val message = e.localizedMessage ?: "Ошибка при оформлении выдачи"
                errorMessage.value = message
                isSubmitting.value = false
            }
        }
    }
}
