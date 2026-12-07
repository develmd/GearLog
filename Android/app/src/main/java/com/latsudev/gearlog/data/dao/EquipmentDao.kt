package com.latsudev.gearlog.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.latsudev.gearlog.data.entity.EquipmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentDao {
    @Query("SELECT * FROM equipment ORDER BY name ASC")
    fun getAllEquipment(): Flow<List<EquipmentEntity>>

    @Query("SELECT * FROM equipment WHERE id = :id")
    fun getEquipmentById(id: Long): Flow<EquipmentEntity?>

    @Query("SELECT * FROM equipment WHERE id = :id")
    suspend fun getEquipmentByIdDirect(id: Long): EquipmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquipment(equipment: EquipmentEntity): Long

    @Update
    suspend fun updateEquipment(equipment: EquipmentEntity): Int

    @Delete
    suspend fun deleteEquipment(equipment: EquipmentEntity): Int

    @Query("UPDATE equipment SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String): Int
}
