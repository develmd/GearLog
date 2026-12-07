package com.latsudev.gearlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.latsudev.gearlog.data.entity.EquipmentEntity
import com.latsudev.gearlog.data.repository.GearLogRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface CatalogUiState {
    object Loading : CatalogUiState
    data class Success(val items: List<EquipmentEntity>) : CatalogUiState
    data class Error(val message: String) : CatalogUiState
}

class CatalogViewModel(private val repository: GearLogRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _selectedCondition = MutableStateFlow<String?>(null)
    val selectedCondition: StateFlow<String?> = _selectedCondition.asStateFlow()

    private val _selectedStatus = MutableStateFlow<String?>(null)
    val selectedStatus: StateFlow<String?> = _selectedStatus.asStateFlow()

    private val _refreshTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<CatalogUiState> = combine(
        _searchQuery,
        _selectedCategory,
        _selectedCondition,
        _selectedStatus,
        _refreshTrigger
    ) { query, category, condition, status, _ ->
        FilterParams(query, category, condition, status)
    }.flatMapLatest { filter ->
        repository.searchAndFilterEquipment(
            query = filter.query,
            category = filter.category,
            condition = filter.condition,
            status = filter.status
        ).map<List<EquipmentEntity>, CatalogUiState> { items ->
            CatalogUiState.Success(items)
        }.catch { e ->
            emit(CatalogUiState.Error(e.localizedMessage ?: "Ошибка загрузки базы данных"))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CatalogUiState.Loading
    )

    fun onQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onCategoryChange(category: String?) {
        _selectedCategory.value = category
    }

    fun onConditionChange(condition: String?) {
        _selectedCondition.value = condition
    }

    fun onStatusChange(status: String?) {
        _selectedStatus.value = status
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = null
        _selectedCondition.value = null
        _selectedStatus.value = null
    }

    fun retry() {
        _refreshTrigger.value += 1
    }

    private data class FilterParams(
        val query: String,
        val category: String?,
        val condition: String?,
        val status: String?
    )

    class Factory(private val repository: GearLogRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CatalogViewModel(repository) as T
        }
    }
}
