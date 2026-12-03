package com.college.gearlog.domain.repository

import com.college.gearlog.domain.model.Equipment
import com.college.gearlog.domain.model.Operation
import kotlinx.coroutines.flow.Flow

interface EquipmentRepository {
    fun getEquipmentList(): Flow<List<Equipment>>
    suspend fun getEquipmentById(id: String): Equipment?
    suspend fun addEquipment(equipment: Equipment)
    suspend fun updateEquipment(equipment: Equipment)
    suspend fun deleteEquipment(id: String)
    suspend fun issueEquipment(equipmentId: String, recipient: String, notes: String?)
    suspend fun returnEquipment(equipmentId: String, notes: String?)
    fun getOperations(): Flow<List<Operation>>
}
