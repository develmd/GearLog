package com.latsudev.gearlog.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.latsudev.gearlog.data.dao.EquipmentDao
import com.latsudev.gearlog.data.dao.OperationDao
import com.latsudev.gearlog.data.entity.EquipmentEntity
import com.latsudev.gearlog.data.entity.OperationEntity

@Database(
    entities = [EquipmentEntity::class, OperationEntity::class],
    version = 1,
    exportSchema = true
)
abstract class GearLogDatabase : RoomDatabase() {

    abstract fun equipmentDao(): EquipmentDao
    abstract fun operationDao(): OperationDao

    companion object {
        @Volatile
        private var INSTANCE: GearLogDatabase? = null

        fun getDatabase(context: Context): GearLogDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GearLogDatabase::class.java,
                    "gearlog_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
