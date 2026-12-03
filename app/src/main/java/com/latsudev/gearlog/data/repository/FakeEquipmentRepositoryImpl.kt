package com.latsudev.gearlog.data.repository

import com.latsudev.gearlog.domain.model.*
import com.latsudev.gearlog.domain.repository.EquipmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class FakeEquipmentRepositoryImpl : EquipmentRepository {

    private val initialEquipment = listOf(
        Equipment(
            id = "1",
            name = "MacBook Pro 16\" M3",
            category = EquipmentCategory.LAPTOP,
            inventoryNumber = "INV-00101",
            serialNumber = "C02G90XYZ",
            condition = EquipmentCondition.EXCELLENT,
            status = EquipmentStatus.AVAILABLE,
            location = "Ауд. 302",
            responsiblePerson = null,
            purchaseDate = "2024-09-15",
            notes = "Основной ноутбук для лаборатории разработки."
        ),
        Equipment(
            id = "2",
            name = "Epson Full HD Projector",
            category = EquipmentCategory.PROJECTOR,
            inventoryNumber = "INV-00204",
            serialNumber = "EP7894512",
            condition = EquipmentCondition.GOOD,
            status = EquipmentStatus.ISSUED,
            location = "Ауд. 410",
            responsiblePerson = "Иванов И.И. (Преподаватель)",
            purchaseDate = "2023-05-10",
            notes = "Используется на лекциях по программированию."
        ),
        Equipment(
            id = "3",
            name = "Sony Alpha 6400 Camera",
            category = EquipmentCategory.CAMERA,
            inventoryNumber = "INV-00312",
            serialNumber = "SN654321",
            condition = EquipmentCondition.EXCELLENT,
            status = EquipmentStatus.AVAILABLE,
            location = "Медиацентр",
            responsiblePerson = null,
            purchaseDate = "2024-01-20",
            notes = "Для записи учебных материалов и видеороликов."
        ),
        Equipment(
            id = "4",
            name = "Shure SM58 Microphones Kit",
            category = EquipmentCategory.AUDIO,
            inventoryNumber = "INV-00405",
            serialNumber = "SH998877",
            condition = EquipmentCondition.SATISFACTORY,
            status = EquipmentStatus.MAINTENANCE,
            location = "Актовый зал",
            responsiblePerson = "Петров П.П. (Звукорежиссер)",
            purchaseDate = "2022-11-05",
            notes = "Требуется замена кабеля одного из микрофонов."
        ),
        Equipment(
            id = "5",
            name = "Rigol Digital Oscilloscope",
            category = EquipmentCategory.MEASURING,
            inventoryNumber = "INV-00588",
            serialNumber = "RG112233",
            condition = EquipmentCondition.EXCELLENT,
            status = EquipmentStatus.AVAILABLE,
            location = "Лаборатория электроники",
            responsiblePerson = null,
            purchaseDate = "2023-08-22",
            notes = "Двухканальный осциллограф для практических занятий."
        )
    )

    private val equipmentFlow = MutableStateFlow(initialEquipment)
    private val operationsFlow = MutableStateFlow<List<Operation>>(
        listOf(
            Operation(
                id = UUID.randomUUID().toString(),
                equipmentId = "2",
                equipmentName = "Epson Full HD Projector",
                type = OperationType.ISSUE,
                timestamp = System.currentTimeMillis() - 86400000 * 2,
                recipientOrMaster = "Иванов И.И. (Преподаватель)",
                notes = "Выдан на проведение открытой лекции."
            ),
            Operation(
                id = UUID.randomUUID().toString(),
                equipmentId = "4",
                equipmentName = "Shure SM58 Microphones Kit",
                type = OperationType.MAINTENANCE_START,
                timestamp = System.currentTimeMillis() - 86400000,
                recipientOrMaster = "Петров П.П. (Звукорежиссер)",
                notes = "Сдан на диагностику кабелей."
            )
        )
    )

    override fun getEquipmentList(): Flow<List<Equipment>> = equipmentFlow.asStateFlow()

    override suspend fun getEquipmentById(id: String): Equipment? {
        return equipmentFlow.value.find { it.id == id }
    }

    override suspend fun addEquipment(equipment: Equipment) {
        val newId = (equipmentFlow.value.size + 1).toString()
        equipmentFlow.update { current ->
            current + equipment.copy(id = newId)
        }
    }

    override suspend fun updateEquipment(equipment: Equipment) {
        equipmentFlow.update { current ->
            current.map { if (it.id == equipment.id) equipment else it }
        }
    }

    override suspend fun deleteEquipment(id: String) {
        equipmentFlow.update { current ->
            current.filter { it.id != id }
        }
    }

    override suspend fun issueEquipment(equipmentId: String, recipient: String, notes: String?) {
        var eqName = ""
        equipmentFlow.update { current ->
            current.map { item ->
                if (item.id == equipmentId) {
                    eqName = item.name
                    item.copy(
                        status = EquipmentStatus.ISSUED,
                        responsiblePerson = recipient
                    )
                } else item
            }
        }
        val operation = Operation(
            id = UUID.randomUUID().toString(),
            equipmentId = equipmentId,
            equipmentName = eqName,
            type = OperationType.ISSUE,
            timestamp = System.currentTimeMillis(),
            recipientOrMaster = recipient,
            notes = notes
        )
        operationsFlow.update { listOf(operation) + it }
    }

    override suspend fun returnEquipment(equipmentId: String, notes: String?) {
        var eqName = ""
        var oldResponsible = ""
        equipmentFlow.update { current ->
            current.map { item ->
                if (item.id == equipmentId) {
                    eqName = item.name
                    oldResponsible = item.responsiblePerson ?: "Не указан"
                    item.copy(
                        status = EquipmentStatus.AVAILABLE,
                        responsiblePerson = null
                    )
                } else item
            }
        }
        val operation = Operation(
            id = UUID.randomUUID().toString(),
            equipmentId = equipmentId,
            equipmentName = eqName,
            type = OperationType.RETURN,
            timestamp = System.currentTimeMillis(),
            recipientOrMaster = oldResponsible,
            notes = notes
        )
        operationsFlow.update { listOf(operation) + it }
    }

    override fun getOperations(): Flow<List<Operation>> = operationsFlow.asStateFlow()

    companion object {
        val Instance: EquipmentRepository by lazy { FakeEquipmentRepositoryImpl() }
    }
}
