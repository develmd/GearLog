package com.latsudev.gearlog.ui.screens.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.latsudev.gearlog.domain.model.EquipmentStatus
import com.latsudev.gearlog.ui.components.StatusBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    equipmentId: String,
    onBackClick: () -> Unit,
    onEditClick: (String) -> Unit,
    onIssueClick: (String) -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val equipment by viewModel.equipment.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Карточка оборудования") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    equipment?.let { eq ->
                        IconButton(onClick = { onEditClick(eq.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        if (equipment == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val eq = equipment!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Text(
                                text = eq.name,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            StatusBadge(status = eq.status)
                        }

                        HorizontalDivider()

                        DetailRow("Категория:", eq.category.displayName)
                        DetailRow("Инвентарный номер:", eq.inventoryNumber)
                        DetailRow("Серийный номер:", eq.serialNumber)
                        DetailRow("Состояние:", eq.condition.displayName)
                        DetailRow("Местоположение:", eq.location)
                        DetailRow("Ответственный:", eq.responsiblePerson ?: "Нет")
                        DetailRow("Дата поступления:", eq.purchaseDate)
                        if (!eq.notes.isNullOrBlank()) {
                            DetailRow("Примечания:", eq.notes)
                        }
                    }
                }

                Button(
                    onClick = { onIssueClick(eq.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val actionText = if (eq.status == EquipmentStatus.ISSUED) "Принять обратно / Возврат" else "Выдать оборудование"
                    Text(actionText)
                }
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Удалить оборудование?") },
                text = { Text("Это действие нельзя отменить.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            viewModel.deleteEquipment(onSuccess = onBackClick)
                        }
                    ) {
                        Text("Удалить", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Отмена")
                    }
                }
            )
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
