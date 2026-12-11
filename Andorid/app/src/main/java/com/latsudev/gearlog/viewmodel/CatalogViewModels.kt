package com.latsudev.gearlog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.latsudev.gearlog.GearLogApplication
import com.latsudev.gearlog.data.db.EquipmentEntity
import com.latsudev.gearlog.data.db.OperationEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CatalogUiState {
    object Loading : CatalogUiState
    data class Success(val items: List<EquipmentEntity>) : CatalogUiState
    data class Error(val message: String) : CatalogUiState
}

sealed interface DetailUiState {
    object Loading : DetailUiState
    data class Success(
        val equipment: EquipmentEntity,
        val operations: List<OperationEntity>
    ) : DetailUiState
    object NotFound : DetailUiState
}

// Хранит состояния поиска, выбранных фильтров и управляет загрузкой списка оборудования
class CatalogViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as GearLogApplication).repository

    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<String?>(null)
    val selectedCondition = MutableStateFlow<String?>(null)
    val selectedStatus = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<CatalogUiState> = combine(
        repository.getAllEquipment(),
        searchQuery,
        selectedCategory,
        selectedCondition,
        selectedStatus
    ) { list, query, category, condition, status ->
        val filteredList = mutableListOf<EquipmentEntity>()
        for (item in list) {
            val matchesQuery = query.isBlank() ||
                    item.name.contains(query, ignoreCase = true) ||
                    item.inventoryNumber.contains(query, ignoreCase = true)
            val matchesCategory = category.isNullOrBlank() || item.category == category
            val matchesCondition = condition.isNullOrBlank() || item.condition == condition
            val matchesStatus = status.isNullOrBlank() || item.status == status

            if (matchesQuery && matchesCategory && matchesCondition && matchesStatus) {
                filteredList.add(item)
            }
        }
        filteredList
    }.flatMapLatest { items ->
        flowOf(CatalogUiState.Success(items))
    }.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        initialValue = CatalogUiState.Loading
    )

    fun onQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onCategoryChange(category: String?) {
        selectedCategory.value = category
    }

    fun onConditionChange(condition: String?) {
        selectedCondition.value = condition
    }

    fun onStatusChange(status: String?) {
        selectedStatus.value = status
    }

    fun resetFilters() {
        searchQuery.value = ""
        selectedCategory.value = null
        selectedCondition.value = null
        selectedStatus.value = null
    }
}

class DetailViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as GearLogApplication).repository
    private val equipmentId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DetailUiState> = equipmentId.flatMapLatest { id ->
        if (id == null || id <= 0L) {
            flowOf(DetailUiState.NotFound)
        } else {
            combine(
                repository.getEquipmentById(id),
                repository.getOperationsForEquipment(id)
            ) { equipment, operations ->
                if (equipment == null) {
                    DetailUiState.NotFound
                } else {
                    DetailUiState.Success(equipment, operations)
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        initialValue = DetailUiState.Loading
    )

    val isSubmitting = MutableStateFlow(false)
    val isDeleted = MutableStateFlow(false)
    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    fun load(id: Long) {
        equipmentId.value = id
    }

    fun returnEquipment() {
        val id = equipmentId.value
        if (id == null) return
        if (isSubmitting.value) return

        isSubmitting.value = true
        viewModelScope.launch {
            try {
                repository.returnEquipment(id)
                _userMessage.emit("Оборудование успешно возвращено")
            } catch (e: Exception) {
                val message = e.localizedMessage ?: "Ошибка при возврате оборудования"
                _userMessage.emit(message)
            } finally {
                isSubmitting.value = false
            }
        }
    }

    fun deleteEquipment(equipment: EquipmentEntity) {
        if (isSubmitting.value) return
        isSubmitting.value = true
        viewModelScope.launch {
            try {
                repository.deleteEquipment(equipment)
                isDeleted.value = true
            } catch (e: Exception) {
                val message = e.localizedMessage ?: "Ошибка при удалении оборудования"
                _userMessage.emit(message)
                isSubmitting.value = false
            }
        }
    }
}
