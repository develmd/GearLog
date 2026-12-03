package com.latsudev.gearlog.ui.screens.issue

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.latsudev.gearlog.domain.model.EquipmentStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueScreen(
    equipmentId: String,
    onBackClick: () -> Unit,
    onDone: () -> Unit,
    viewModel: IssueViewModel = viewModel()
) {
    val equipment by viewModel.equipment.collectAsState()
    val recipient by viewModel.recipient.collectAsState()
    val notes by viewModel.notes.collectAsState()

    val isIssued = equipment?.status == EquipmentStatus.ISSUED

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isIssued) "Возврат оборудования" else "Выдача оборудования") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            equipment?.let { eq ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = eq.name, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Инв. №: ${eq.inventoryNumber}", style = MaterialTheme.typography.bodyMedium)
                        if (isIssued && !eq.responsiblePerson.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Текущий получатель: ${eq.responsiblePerson}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            if (!isIssued) {
                OutlinedTextField(
                    value = recipient,
                    onValueChange = { viewModel.recipient.value = it },
                    label = { Text("ФИО / Получатель (Преподаватель, студент)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { viewModel.notes.value = it },
                label = { Text("Комментарий / Примечание") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Button(
                onClick = { viewModel.performAction(onDone) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isIssued) "Подтвердить возврат" else "Выдать оборудование")
            }
        }
    }
}
