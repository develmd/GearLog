package com.latsudev.gearlog.ui

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.latsudev.gearlog.viewmodel.EquipmentFormViewModel
import com.latsudev.gearlog.viewmodel.IssueFormViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)  // Экран добавления или редактирования оборудования
@Composable
fun EquipmentFormScreen(
    viewModel: EquipmentFormViewModel,
    onNavigateBack: () -> Unit
) { // Подписываем на все поля формы и состояния из ViewModel
    val name by viewModel.name.collectAsState()
    val inventoryNumber by viewModel.inventoryNumber.collectAsState()
    val category by viewModel.category.collectAsState()
    val condition by viewModel.condition.collectAsState()
    val photoUri by viewModel.photoUri.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isSaved by viewModel.isSaved.collectAsState()

    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult( /// Лаунчер для открытия системной галереи и выбора фото
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try { // Закрепляем постоянные права на чтение фото
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            } // Передаёn ссылку на выбранное фото во ViewModel
            viewModel.onPhotoUriSelected(uri.toString())
        }
    }

    LaunchedEffect(isSaved) { // Если сохранение прошло успешно — показываем тост и уходим назад
        if (isSaved) {
            Toast.makeText(context, "Оборудование сохранено", Toast.LENGTH_SHORT).show()
            onNavigateBack()
        }
    }
            // Меняем заголовки в зависимости от того, создаём мы товар или редактируем
    val titleText = if (viewModel.isEditing) "Редактирование" else "Добавление оборудования"
    val buttonPhotoText = if (photoUri.isNullOrBlank()) "Выбрать фото из галереи" else "Изменить фото"

    Scaffold( // Каркас экрана с верхней шапкой
        topBar = {
            TopAppBar(
                title = { Text(titleText) },
                navigationIcon = { // Кнопка «Назад»
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues -> // Прокручиваемая колонка со всеми полями формы
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(  // Блок предпросмотра фото
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (!photoUri.isNullOrBlank()) { // Если фото выбрано — показываем его
                    AsyncImage(
                        model = photoUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        error = rememberVectorPainter(Icons.Default.Inventory2)
                    )
                } else { // если нет, то заглушка-иконка
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }

            OutlinedButton( //Кнопка открытия галереи
                onClick = { photoPickerLauncher.launch(arrayOf("image/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.AddPhotoAlternate, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(buttonPhotoText)
            }

            val currentError = errorMessage //Если есть текст ошибки валидации — выводим его красным
            if (!currentError.isNullOrBlank()) {
                Text(
                    text = currentError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
                        //Поле ввода названия
            val hasNameError = currentError?.contains("название", ignoreCase = true) == true
            OutlinedTextField(
                value = name,
                onValueChange = { text ->
                    viewModel.onNameChange(text)
                },
                label = { Text("Название оборудования *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = hasNameError
            )
                            //Поле ввода инвентарного номера
            val hasInvError = currentError?.contains("инвентарный", ignoreCase = true) == true
            OutlinedTextField(
                value = inventoryNumber,
                onValueChange = { text ->
                    viewModel.onInventoryNumberChange(text)
                },
                label = { Text("Инвентарный номер *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = hasInvError
            )
                            //Переключатель для выпадающего списка категорий
            var categoryExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox( // Выпадающий список категорий
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded }
            ) {
                OutlinedTextField( // Поле только для чтения, по нажатию открывает список
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Категория") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu( // Само выпадающее меню со списком вариантов
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    for (option in EquipmentEntity.CATEGORIES) { // Перебираем все категории из констант
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                viewModel.onCategoryChange(option)
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            var conditionExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = conditionExpanded,
                onExpandedChange = { conditionExpanded = !conditionExpanded }
            ) {
                OutlinedTextField(
                    value = condition,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Состояние") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = conditionExpanded) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = conditionExpanded,
                    onDismissRequest = { conditionExpanded = false }
                ) {
                    for (option in EquipmentEntity.CONDITIONS) {
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                viewModel.onConditionChange(option)
                                conditionExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button( // Кнопка сохранения оборудовани
                onClick = { viewModel.saveEquipment() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !isSubmitting
            ) {
                if (isSubmitting) { // Если идёт сохранение — крутим индикатор загрузки
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else { // Иначе пишем «Сохранить»
                    Text("Сохранить")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueFormScreen(
    viewModel: IssueFormViewModel,
    onNavigateBack: () -> Unit
) {
    val equipment by viewModel.equipment.collectAsState()
    val recipient by viewModel.recipient.collectAsState()
    val plannedReturnDateMs by viewModel.plannedReturnDateMs.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isIssued by viewModel.isIssued.collectAsState()

    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()) }

    LaunchedEffect(isIssued) {
        if (isIssued) {
            Toast.makeText(context, "Оборудование успешно выдано", Toast.LENGTH_SHORT).show()
            onNavigateBack()
        }
    }

    val calendar = Calendar.getInstance()
    calendar.timeInMillis = plannedReturnDateMs

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val selectedCalendar = Calendar.getInstance()
            selectedCalendar.set(Calendar.YEAR, year)
            selectedCalendar.set(Calendar.MONTH, month)
            selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            selectedCalendar.set(Calendar.HOUR_OF_DAY, 23)
            selectedCalendar.set(Calendar.MINUTE, 59)
            selectedCalendar.set(Calendar.SECOND, 59)
            viewModel.onPlannedReturnDateChange(selectedCalendar.timeInMillis)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )
    datePickerDialog.datePicker.minDate = System.currentTimeMillis()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Оформление выдачи") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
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
            val item = equipment
            if (item != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = item.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Инвентарный №: ${item.inventoryNumber}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            val currentError = errorMessage
            if (!currentError.isNullOrBlank()) {
                Text(
                    text = currentError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            val hasRecipientError = currentError?.contains("получател", ignoreCase = true) == true
            OutlinedTextField(
                value = recipient,
                onValueChange = { text ->
                    viewModel.onRecipientChange(text)
                },
                label = { Text("ФИО / Подразделение получателя *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = hasRecipientError
            )

            Text(
                text = "Плановый срок возврата:",
                style = MaterialTheme.typography.labelLarge
            )

            val formattedDate = dateFormat.format(Date(plannedReturnDateMs))
            OutlinedButton(
                onClick = { datePickerDialog.show() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(formattedDate)
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.issueEquipment() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Подтвердить выдачу")
                }
            }
        }
    }
}
