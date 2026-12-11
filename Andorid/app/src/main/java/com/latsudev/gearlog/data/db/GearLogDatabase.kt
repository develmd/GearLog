package com.latsudev.gearlog.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.withTransaction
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

@Database(
    entities = [EquipmentEntity::class, OperationEntity::class],
    version = 1,
    exportSchema = true
)
abstract class GearLogDatabase : RoomDatabase() {

    abstract fun equipmentDao(): EquipmentDao
    abstract fun operationDao(): OperationDao

    suspend fun issueEquipment(equipmentId: Long, recipient: String, plannedReturnDate: Long) {
        withTransaction {
            val equipment = equipmentDao().getEquipmentByIdDirect(equipmentId)
            if (equipment == null) {
                throw IllegalArgumentException("Оборудование не найдено")
            }

            if (equipment.status != EquipmentEntity.STATUS_AVAILABLE) {
                throw IllegalStateException("Оборудование недоступно для выдачи (текущий статус: ${equipment.status})")
            }

            val recipientName = recipient.trim()
            val currentTime = System.currentTimeMillis()
            val operation = OperationEntity(
                equipmentId = equipmentId,
                recipient = recipientName,
                issueDate = currentTime,
                plannedReturnDate = plannedReturnDate,
                actualReturnDate = null
            )

            operationDao().insertOperation(operation)
            equipmentDao().updateStatus(equipmentId, EquipmentEntity.STATUS_ISSUED)
        }
    }

    suspend fun returnEquipment(equipmentId: Long) {
        withTransaction {
            val equipment = equipmentDao().getEquipmentByIdDirect(equipmentId)
            if (equipment == null) {
                throw IllegalArgumentException("Оборудование не найдено")
            }

            if (equipment.status != EquipmentEntity.STATUS_ISSUED) {
                throw IllegalStateException("Оборудование не числится как выданное")
            }

            val activeOperation = operationDao().getActiveOperationForEquipment(equipmentId)
            if (activeOperation == null) {
                throw IllegalStateException("Активная запись о выдаче не найдена")
            }

            val currentTime = System.currentTimeMillis()
            val updatedOperation = activeOperation.copy(
                actualReturnDate = currentTime
            )

            operationDao().updateOperation(updatedOperation)
            equipmentDao().updateStatus(equipmentId, EquipmentEntity.STATUS_AVAILABLE)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: GearLogDatabase? = null

        fun getDatabase(context: Context): GearLogDatabase {
            val currentInstance = INSTANCE
            if (currentInstance != null) {
                return currentInstance
            }

            synchronized(this) {
                val newInstance = Room.databaseBuilder(
                    context.applicationContext,
                    GearLogDatabase::class.java,
                    "gearlog_database"
                ).build()

                INSTANCE = newInstance
                return newInstance
            }
        }
    }
}
