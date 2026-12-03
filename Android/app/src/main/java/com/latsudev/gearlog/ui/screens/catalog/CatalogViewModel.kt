package com.latsudev.gearlog.ui.screens.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.latsudev.gearlog.data.repository.FakeEquipmentRepositoryImpl
import com.latsudev.gearlog.domain.model.Equipment
import com.latsudev.gearlog.domain.model.EquipmentCategory
import com.latsudev.gearlog.domain.repository.EquipmentRepository
import kotlinx.coroutines.flow.*

class CatalogViewModel(
    private val repository: EquipmentRepository = FakeEquipmentRepositoryImpl.Instance
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<EquipmentCategory?>(null)
    val selectedCategory: StateFlow<EquipmentCategory?> = _selectedCategory.asStateFlow()

    val equipmentList: StateFlow<List<Equipment>> = combine(
        repository.getEquipmentList(),
        _searchQuery,
        _selectedCategory
    ) { list, query, category ->
        list.filter { item ->
            val matchesQuery = query.isBlank() ||
                    item.name.contains(query, ignoreCase = true) ||
                    item.inventoryNumber.contains(query, ignoreCase = true) ||
                    item.serialNumber.contains(query, ignoreCase = true)
            val matchesCategory = category == null || item.category == category
            matchesQuery && matchesCategory
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: EquipmentCategory?) {
        _selectedCategory.value = category
    }
}
