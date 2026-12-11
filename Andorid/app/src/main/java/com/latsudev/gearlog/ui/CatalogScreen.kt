package com.latsudev.gearlog.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.latsudev.gearlog.data.db.EquipmentEntity
import com.latsudev.gearlog.viewmodel.CatalogUiState
import com.latsudev.gearlog.viewmodel.CatalogViewModel

// Главный экран каталога оборудования: объединяет поиск, фильтры, список и кнопку добавления
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToAddEquipment: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedCondition by viewModel.selectedCondition.collectAsState()
    val selectedStatus by viewModel.selectedStatus.collectAsState()

    var showFilterRow by remember { mutableStateOf(false) }

    val hasQuery = searchQuery.isNotBlank()
    val hasCategory = selectedCategory != null
    val hasCondition = selectedCondition != null
    val hasStatus = selectedStatus != null
    val hasActiveFilters = hasQuery || hasCategory || hasCondition || hasStatus

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Журнал оборудования") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { showFilterRow = !showFilterRow }) {
                        val iconColor = if (hasActiveFilters) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = null,
                            tint = iconColor
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddEquipment,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { text ->
                    viewModel.onQueryChange(text)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Поиск по названию или инв. №...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            AnimatedVisibility(visible = showFilterRow || hasActiveFilters) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val categoryLabel = selectedCategory ?: "Категория"
                        FilterDropdownChip(
                            label = categoryLabel,
                            isSelected = selectedCategory != null,
                            options = EquipmentEntity.CATEGORIES,
                            onOptionSelected = { category ->
                                viewModel.onCategoryChange(category)
                            }
                        )

                        val conditionLabel = selectedCondition ?: "Состояние"
                        FilterDropdownChip(
                            label = conditionLabel,
                            isSelected = selectedCondition != null,
                            options = EquipmentEntity.CONDITIONS,
                            onOptionSelected = { condition ->
                                viewModel.onConditionChange(condition)
                            }
                        )

                        val statusLabel = selectedStatus ?: "Статус"
                        FilterDropdownChip(
                            label = statusLabel,
                            isSelected = selectedStatus != null,
                            options = EquipmentEntity.STATUSES,
                            onOptionSelected = { status ->
                                viewModel.onStatusChange(status)
                            }
                        )

                        if (hasActiveFilters) {
                            TextButton(onClick = { viewModel.resetFilters() }) {
                                Text("Сбросить все")
                            }
                        }
                    }
                }
            }

            val state = uiState
            if (state is CatalogUiState.Loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (state is CatalogUiState.Error) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = state.message, color = MaterialTheme.colorScheme.error)
                }
            } else if (state is CatalogUiState.Success) {
                val itemsList = state.items
                if (itemsList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Inventory2,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            val emptyText = if (hasActiveFilters) "Ничего не найдено" else "Список оборудования пуст"
                            Text(
                                text = emptyText,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items = itemsList, key = { equipment -> equipment.id }) { equipment ->
                            EquipmentItemCard(
                                equipment = equipment,
                                onClick = {
                                    onNavigateToDetail(equipment.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
