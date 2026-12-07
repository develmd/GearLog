package com.latsudev.gearlog.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.latsudev.gearlog.data.entity.OperationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OperationDao {
    @Query("SELECT * FROM operations WHERE equipmentId = :equipmentId ORDER BY issueDate DESC")
    fun getOperationsForEquipment(equipmentId: Long): Flow<List<OperationEntity>>

    @Query("SELECT * FROM operations WHERE equipmentId = :equipmentId AND actualReturnDate IS NULL ORDER BY issueDate DESC LIMIT 1")
    suspend fun getActiveOperationForEquipment(equipmentId: Long): OperationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOperation(operation: OperationEntity): Long

    @Update
    suspend fun updateOperation(operation: OperationEntity): Int
}
