package com.latsudev.gearlog.data.repository

import androidx.room.withTransaction
import com.latsudev.gearlog.data.db.GearLogDatabase
import com.latsudev.gearlog.data.entity.EquipmentEntity
import com.latsudev.gearlog.data.entity.OperationEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GearLogRepository(private val database: GearLogDatabase) {

    private val equipmentDao = database.equipmentDao()
    private val operationDao = database.operationDao()

    fun getAllEquipment(): Flow<List<EquipmentEntity>> = equipmentDao.getAllEquipment()

    fun searchAndFilterEquipment(
        query: String,
        category: String?,
        condition: String?,
        status: String?
    ): Flow<List<EquipmentEntity>> {
        return equipmentDao.getAllEquipment().map { list ->
            list.filter { item ->
                val matchesQuery = query.isBlank() ||
                        item.name.contains(query, ignoreCase = true) ||
                        item.inventoryNumber.contains(query, ignoreCase = true)

                val matchesCategory = category.isNullOrBlank() || item.category == category
                val matchesCondition = condition.isNullOrBlank() || item.condition == condition
                val matchesStatus = status.isNullOrBlank() || item.status == status

                matchesQuery && matchesCategory && matchesCondition && matchesStatus
            }
        }
    }

    fun getEquipmentById(id: Long): Flow<EquipmentEntity?> = equipmentDao.getEquipmentById(id)

    suspend fun getEquipmentByIdDirect(id: Long): EquipmentEntity? =
        equipmentDao.getEquipmentByIdDirect(id)

    suspend fun saveEquipment(equipment: EquipmentEntity): Long {
        require(equipment.name.isNotBlank()) { "Название оборудования не может быть пустым" }
        require(equipment.inventoryNumber.isNotBlank()) { "Инвентарный номер не может быть пустым" }

        return if (equipment.id == 0L) {
            equipmentDao.insertEquipment(equipment)
        } else {
            equipmentDao.updateEquipment(equipment)
            equipment.id
        }
    }

    suspend fun deleteEquipment(equipment: EquipmentEntity) {
        equipmentDao.deleteEquipment(equipment)
    }

    fun getOperationsForEquipment(equipmentId: Long): Flow<List<OperationEntity>> =
        operationDao.getOperationsForEquipment(equipmentId)

    suspend fun issueEquipment(
        equipmentId: Long,
        recipient: String,
        plannedReturnDate: Long
    ) {
        require(recipient.isNotBlank()) { "Получатель не может быть пустым" }
        require(plannedReturnDate > System.currentTimeMillis()) { "Плановая дата возврата должна быть в будущем" }

        database.withTransaction {
            val equipment = equipmentDao.getEquipmentByIdDirect(equipmentId)
                ?: throw IllegalArgumentException("Оборудование не найдено")

            if (equipment.status != EquipmentEntity.STATUS_AVAILABLE) {
                throw IllegalStateException("Оборудование недоступно для выдачи (текущий статус: ${equipment.status})")
            }

            val operation = OperationEntity(
                equipmentId = equipmentId,
                recipient = recipient.trim(),
                issueDate = System.currentTimeMillis(),
                plannedReturnDate = plannedReturnDate,
                actualReturnDate = null
            )

            operationDao.insertOperation(operation)
            equipmentDao.updateStatus(equipmentId, EquipmentEntity.STATUS_ISSUED)
        }
    }

    suspend fun returnEquipment(equipmentId: Long) {
        database.withTransaction {
            val equipment = equipmentDao.getEquipmentByIdDirect(equipmentId)
                ?: throw IllegalArgumentException("Оборудование не найдено")

            if (equipment.status != EquipmentEntity.STATUS_ISSUED) {
                throw IllegalStateException("Оборудование не числится как выданное")
            }

            val activeOperation = operationDao.getActiveOperationForEquipment(equipmentId)
                ?: throw IllegalStateException("Активная запись о выдаче не найдена")

            val updatedOperation = activeOperation.copy(
                actualReturnDate = System.currentTimeMillis()
            )

            operationDao.updateOperation(updatedOperation)
            equipmentDao.updateStatus(equipmentId, EquipmentEntity.STATUS_AVAILABLE)
        }
    }
}
