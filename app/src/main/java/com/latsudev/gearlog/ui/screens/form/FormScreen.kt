package com.latsudev.gearlog.ui.screens.form

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.latsudev.gearlog.domain.model.EquipmentCategory
import com.latsudev.gearlog.domain.model.EquipmentCondition

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    viewModel: FormViewModel = viewModel()
) {
    val isEditMode by viewModel.isEditMode.collectAsState()
    val name by viewModel.name.collectAsState()
    val category by viewModel.category.collectAsState()
    val inventoryNumber by viewModel.inventoryNumber.collectAsState()
    val serialNumber by viewModel.serialNumber.collectAsState()
    val condition by viewModel.condition.collectAsState()
    val location by viewModel.location.collectAsState()
    val notes by viewModel.notes.collectAsState()

    var categoryExpanded by remember { mutableStateOf(false) }
    var conditionExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Редактировать оборудование" else "Новое оборудование") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.name.value = it },
                label = { Text("Название") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Category Dropdown
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded }
            ) {
                OutlinedTextField(
                    value = category.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Категория") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    EquipmentCategory.entries.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.displayName) },
                            onClick = {
                                viewModel.category.value = cat
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = inventoryNumber,
                onValueChange = { viewModel.inventoryNumber.value = it },
                label = { Text("Инвентарный номер") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = serialNumber,
                onValueChange = { viewModel.serialNumber.value = it },
                label = { Text("Серийный номер") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Condition Dropdown
            ExposedDropdownMenuBox(
                expanded = conditionExpanded,
                onExpandedChange = { conditionExpanded = !conditionExpanded }
            ) {
                OutlinedTextField(
                    value = condition.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Состояние") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = conditionExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                )
                ExposedDropdownMenu(
                    expanded = conditionExpanded,
                    onDismissRequest = { conditionExpanded = false }
                ) {
                    EquipmentCondition.entries.forEach { cond ->
                        DropdownMenuItem(
                            text = { Text(cond.displayName) },
                            onClick = {
                                viewModel.condition.value = cond
                                conditionExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = location,
                onValueChange = { viewModel.location.value = it },
                label = { Text("Местоположение (аудитория/склад)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { viewModel.notes.value = it },
                label = { Text("Примечания") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Button(
                onClick = { viewModel.saveEquipment(onSaved) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditMode) "Сохранить изменения" else "Добавить оборудование")
            }
        }
    }
}
