package com.latsudev.gearlog.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.latsudev.gearlog.data.db.EquipmentEntity
import com.latsudev.gearlog.data.db.OperationEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FilterDropdownChip(
    label: String,
    isSelected: Boolean,
    options: List<String>,
    onOptionSelected: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        FilterChip(
            selected = isSelected,
            onClick = { expanded = true },
            label = { Text(label) }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Все") },
                onClick = {
                    onOptionSelected(null)
                    expanded = false
                }
            )
            for (option in options) {
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun EquipmentItemCard(
    equipment: EquipmentEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                val photo = equipment.photoUri
                if (!photo.isNullOrBlank()) {
                    AsyncImage(
                        model = photo,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        error = rememberVectorPainter(Icons.Default.Inventory2)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = equipment.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Инв. №: ${equipment.inventoryNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusChip(status = equipment.status)
                    AssistChip(
                        onClick = {},
                        label = { Text(equipment.category, style = MaterialTheme.typography.labelSmall) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
        }
    }
}

@Composable
fun StatusChip(status: String) {
    val bgColor: Color
    val textColor: Color

    if (status == EquipmentEntity.STATUS_AVAILABLE) {
        bgColor = Color(0xFFE8F5E9)
        textColor = Color(0xFF2E7D32)
    } else if (status == EquipmentEntity.STATUS_ISSUED) {
        bgColor = Color(0xFFFFF3E0)
        textColor = Color(0xFFE65100)
    } else if (status == EquipmentEntity.STATUS_MAINTENANCE) {
        bgColor = Color(0xFFFFEBEE)
        textColor = Color(0xFFC62828)
    } else {
        bgColor = MaterialTheme.colorScheme.surfaceVariant
        textColor = MaterialTheme.colorScheme.onSurfaceVariant
    }

    AssistChip(
        onClick = {},
        label = { Text(status, style = MaterialTheme.typography.labelSmall) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = bgColor,
            labelColor = textColor
        )
    )
}

@Composable
fun DetailRow(label: String, value: String) {
    Row( //располагает элементы горизонтально в одну линию
        modifier = Modifier.fillMaxWidth(), //растягивает строку на всю ширину экрана.
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text( //выводит название характеристики слева
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline
        )
        Text( //выводит само значение справа
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun OperationItemCard(operation: OperationEntity) {
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    Card( //Сама карточка во всю ширину с лёгкой тенью
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column( //Колонка для элементов друг под другом с отступами
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row( //Верхняя строчка: разносит текст по левому и правому краям
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text( // Имя получателя слева
                    text = "Получатель: ${operation.recipient}",
                    style = MaterialTheme.typography.titleMedium
                )
                                // Проверка: если даты возврата нет — пишем красным "На руках"
                if (operation.actualReturnDate == null) {
                    Text(
                        text = "На руках",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {        // Иначе пишем "Возвращено"
                    Text(
                        text = "Возвращено",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            val issueDateText = dateFormat.format(Date(operation.issueDate)) // Превращаем время выдачи в понятный текст (день.месяц.год часы:минуты)
            val plannedDateText = dateFormat.format(Date(operation.plannedReturnDate)) // Превращаем планируемую дату возврата в понятный текст

            Text( // Выводит строку с датой выдачи
                text = "Выдано: $issueDateText",
                style = MaterialTheme.typography.bodySmall
            )
            Text( // Выводим строку с планируемой датой возврата
                text = "План возврата: $plannedDateText",
                style = MaterialTheme.typography.bodySmall
            )

            val actualReturnDate = operation.actualReturnDate // Запоминаем реальную дату возврата
            if (actualReturnDate != null) { // Проверяет: если оборудование уже вернули
                val actualDateText = dateFormat.format(Date(actualReturnDate)) // Превращает дату в понятный текст
                Text( // Выводим строчку с реальной датой возврата
                    text = "Факт возврата: $actualDateText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
