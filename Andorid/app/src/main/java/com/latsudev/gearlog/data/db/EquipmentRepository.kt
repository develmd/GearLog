package com.latsudev.gearlog.data.db

import kotlinx.coroutines.flow.Flow

class EquipmentRepository(private val database: GearLogDatabase) {
    fun getAllEquipment(): Flow<List<EquipmentEntity>> {
        return database.equipmentDao().getAllEquipment()
    }

    fun getEquipmentById(id: Long): Flow<EquipmentEntity?> {
        return database.equipmentDao().getEquipmentById(id)
    }

    suspend fun getEquipmentByIdDirect(id: Long): EquipmentEntity? {
        return database.equipmentDao().getEquipmentByIdDirect(id)
    }

    suspend fun saveEquipment(equipment: EquipmentEntity): Long {
        val currentId = equipment.id
        if (currentId == 0L) {
            return database.equipmentDao().insertEquipment(equipment)
        } else {
            database.equipmentDao().updateEquipment(equipment)
            return currentId
        }
    }

    suspend fun deleteEquipment(equipment: EquipmentEntity) {
        database.equipmentDao().deleteEquipment(equipment)
    }

    fun getOperationsForEquipment(equipmentId: Long): Flow<List<OperationEntity>> {
        return database.operationDao().getOperationsForEquipment(equipmentId)
    }

    suspend fun issueEquipment(equipmentId: Long, recipient: String, plannedReturnDate: Long) {
        database.issueEquipment(equipmentId, recipient, plannedReturnDate)
    }

    suspend fun returnEquipment(equipmentId: Long) {
        database.returnEquipment(equipmentId)
    }
}
