package com.latsudev.gearlog.ui

import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.AssignmentReturn
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.latsudev.gearlog.data.db.EquipmentEntity
import com.latsudev.gearlog.viewmodel.DetailUiState
import com.latsudev.gearlog.viewmodel.DetailViewModel

@OptIn(ExperimentalMaterial3Api::class) // испоьзуем элементы дизайна Material 3
@Composable
fun EquipmentDetailScreen(
    viewModel: DetailViewModel, // мозг экрана
    onNavigateBack: () -> Unit, // для возврата на прошлый экран
    onNavigateToEdit: (Long) -> Unit, // переход на экран редактирования
    onNavigateToIssue: (Long) -> Unit // переход на экран выдачи
) {
    val uiState by viewModel.uiState.collectAsState() // следит за состоянием экрана
    val isSubmitting by viewModel.isSubmitting.collectAsState() // смотрит идёт ли сейчас отправка or saved data
    val isDeleted by viewModel.isDeleted.collectAsState() // смотрит оборудование удалено или нет
    val context = LocalContext.current // получаем доступ к андроид для вспыв. увед.
            //показывать ли окошко с вопросом «Точно удалить?»
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isDeleted) { // Запускается автомат каждый раз, когда меняется isDeleted
        if (isDeleted) { // Если оборудование успешно удалили
            Toast.makeText(context, "Оборудование удалено", Toast.LENGTH_SHORT).show() //короткое сообщение снизу экрана
            onNavigateBack() // Возвращает на предыдущий экран
        }
    }

    LaunchedEffect(Unit) { //Запускается один раз при открытии экрана и работает в фоне
        viewModel.userMessage.collect { message -> //Постоянно слушает сообщения от ViewModel
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            //Как только пришло новое сообщение — показываем его внизу экрана
        }
    }

    Scaffold( //Каркас экрана
        topBar = { //настройка верхней шапки экрана
            TopAppBar( //Заголовок в шапке
                title = { Text("Карточка оборудования") },
                navigationIcon = { //Кнопка слева в шапке
                    IconButton(onClick = onNavigateBack) { //Кликабельная кнопка-иконка
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = { // Кнопки действий в правой части верхней шапки
                    val state = uiState
                    if (state is DetailUiState.Success) { // Показывает кнопки если данные успешно загрузились
                        val equipment = state.equipment
                        IconButton(onClick = { onNavigateToEdit(equipment.id) }) { // Кнопка редактирования
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null)
                        }
                        IconButton(onClick = { showDeleteDialog = true }) { // Кнопка удаления
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors( // Настраиваем цвета верхней шапки
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box( // Главный контейнер экрана
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val state = uiState //Сохраняем текущее состояние экрана
            if (state is DetailUiState.Loading) { //Если данные ещё грузятся — показываем крутящийся индикатор
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center)) // Если оборудование не нашли — пишем на центре экрана
            } else if (state is DetailUiState.NotFound) { // Если всё успешно загрузилось
                Text(
                    text = "Оборудование не найдено",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.titleMedium
                )
            } else if (state is DetailUiState.Success) { // Если всё успешно загрузилось
                val equipment = state.equipment // Достаём данные о самом оборудовании
                val operations = state.operations // Достаём историю всех выдач

                LazyColumn( //Вертикальный прокручиваемый список
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { // Первый отдельный блок в списке
                        Box( // Контейнер для картинки или заглушки
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center //Выравниваем содержимое ровно по центру
                        ) {
                            val photo = equipment.photoUri // Достаём ссылку или путь к фото
                            if (!photo.isNullOrBlank()) { // проверка если ссылка на фото есть
                                AsyncImage(
                                    model = photo, // Откуда брать картинку
                                    contentDescription = null, // Описание для озвучки экрана
                                    modifier = Modifier.fillMaxSize(), //фото на весь размер
                                    contentScale = ContentScale.Crop, //Обрезка края фото
                                    error = rememberVectorPainter(Icons.Default.Inventory2) //Если фото не загрузится
                                )
                            } else {
                                Icon( //иконка-заглушку если не получилось найти
                                    imageVector = Icons.Default.Inventory2,
                                    contentDescription = null,
                                    modifier = Modifier.size(96.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = equipment.name, style = MaterialTheme.typography.headlineMedium)
                            Row( // Строчка, где статус и номер стоят рядом по горизонтали
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusChip(status = equipment.status) //Плашка с текущим статусом
                                Text( // Текст с инвентарным номером оборудования
                                    text = "Инв. №: ${equipment.inventoryNumber}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Card( //Карточка во всю ширину с слегка выделенным фоном из темы
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column( //Колонка внутри карточки с отступом от краёв и между строками
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DetailRow(label = "Категория", value = equipment.category)
                                HorizontalDivider()
                                DetailRow(label = "Состояние", value = equipment.condition)
                            }
                        }
                    }

                    item {
                        Row( // Горизонтальная строка во всю ширину с отступом
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (equipment.status == EquipmentEntity.STATUS_AVAILABLE) {
                                Button( // Показывает кнопку «Выдать
                                    onClick = { onNavigateToIssue(equipment.id) },
                                    modifier = Modifier.weight(1f),
                                    enabled = !isSubmitting
                                ) {
                                    Icon(imageVector = Icons.Default.Handshake, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Выдать")
                                }
                            }

                            if (equipment.status == EquipmentEntity.STATUS_ISSUED) {
                                Button( // Показывает кнопку «Вернуть»
                                    onClick = { viewModel.returnEquipment() },
                                    modifier = Modifier.weight(1f),
                                    enabled = !isSubmitting,
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                ) {
                                    Icon(imageVector = Icons.AutoMirrored.Filled.AssignmentReturn, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Вернуть")
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "История операций",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    if (operations.isEmpty()) { // Проверяет если список операций пуст
                        item { //пишем пустой блок с текстом
                            Text(
                                text = "История пока пуста",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    } else {
                        items(operations) { operation -> // Проходим по всем операциям и для каждой рисуем карточку
                            OperationItemCard(operation = operation)
                        }
                    }
                }

                if (showDeleteDialog) { // Проверяет если включён переключатель показа окна удаления
                    AlertDialog(
                        onDismissRequest = { showDeleteDialog = false },
                        title = { Text("Удалить оборудование?") },
                        text = { Text("Вы уверены, что хотите удалить «${equipment.name}»? Это действие нельзя отменить.") },
                        confirmButton = { // Кнопка подтверждения («Удалить»)
                            TextButton(
                                onClick = {
                                    showDeleteDialog = false // Прячем диалоговое окно
                                    viewModel.deleteEquipment(equipment) //удаление оборудования через ViewModel
                                }
                            ) {
                                Text("Удалить", color = MaterialTheme.colorScheme.error)
                            }
                        },
                        dismissButton = { // Кнопка отмены
                            TextButton(onClick = { showDeleteDialog = false }) {
                                Text("Отмена")
                            }
                        }
                    )
                }
            }
        }
    }
}
