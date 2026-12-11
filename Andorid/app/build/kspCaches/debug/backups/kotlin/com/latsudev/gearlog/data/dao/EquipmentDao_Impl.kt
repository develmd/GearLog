package com.latsudev.gearlog.`data`.dao

import android.database.Cursor
import android.os.CancellationSignal
import androidx.room.CoroutinesRoom
import androidx.room.CoroutinesRoom.Companion.execute
import androidx.room.EntityDeletionOrUpdateAdapter
import androidx.room.EntityInsertionAdapter
import androidx.room.RoomDatabase
import androidx.room.RoomSQLiteQuery
import androidx.room.RoomSQLiteQuery.Companion.acquire
import androidx.room.SharedSQLiteStatement
import androidx.room.util.createCancellationSignal
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.query
import androidx.sqlite.db.SupportSQLiteStatement
import com.latsudev.gearlog.`data`.entity.EquipmentEntity
import java.lang.Class
import java.util.ArrayList
import java.util.concurrent.Callable
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.jvm.JvmStatic
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION"])
public class EquipmentDao_Impl(
  __db: RoomDatabase,
) : EquipmentDao {
  private val __db: RoomDatabase

  private val __insertionAdapterOfEquipmentEntity: EntityInsertionAdapter<EquipmentEntity>

  private val __deletionAdapterOfEquipmentEntity: EntityDeletionOrUpdateAdapter<EquipmentEntity>

  private val __updateAdapterOfEquipmentEntity: EntityDeletionOrUpdateAdapter<EquipmentEntity>

  private val __preparedStmtOfUpdateStatus: SharedSQLiteStatement
  init {
    this.__db = __db
    this.__insertionAdapterOfEquipmentEntity = object :
        EntityInsertionAdapter<EquipmentEntity>(__db) {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `equipment` (`id`,`name`,`inventoryNumber`,`category`,`condition`,`status`,`photoUri`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SupportSQLiteStatement, entity: EquipmentEntity) {
        statement.bindLong(1, entity.id)
        statement.bindString(2, entity.name)
        statement.bindString(3, entity.inventoryNumber)
        statement.bindString(4, entity.category)
        statement.bindString(5, entity.condition)
        statement.bindString(6, entity.status)
        val _tmpPhotoUri: String? = entity.photoUri
        if (_tmpPhotoUri == null) {
          statement.bindNull(7)
        } else {
          statement.bindString(7, _tmpPhotoUri)
        }
      }
    }
    this.__deletionAdapterOfEquipmentEntity = object :
        EntityDeletionOrUpdateAdapter<EquipmentEntity>(__db) {
      protected override fun createQuery(): String = "DELETE FROM `equipment` WHERE `id` = ?"

      protected override fun bind(statement: SupportSQLiteStatement, entity: EquipmentEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfEquipmentEntity = object :
        EntityDeletionOrUpdateAdapter<EquipmentEntity>(__db) {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `equipment` SET `id` = ?,`name` = ?,`inventoryNumber` = ?,`category` = ?,`condition` = ?,`status` = ?,`photoUri` = ? WHERE `id` = ?"

      protected override fun bind(statement: SupportSQLiteStatement, entity: EquipmentEntity) {
        statement.bindLong(1, entity.id)
        statement.bindString(2, entity.name)
        statement.bindString(3, entity.inventoryNumber)
        statement.bindString(4, entity.category)
        statement.bindString(5, entity.condition)
        statement.bindString(6, entity.status)
        val _tmpPhotoUri: String? = entity.photoUri
        if (_tmpPhotoUri == null) {
          statement.bindNull(7)
        } else {
          statement.bindString(7, _tmpPhotoUri)
        }
        statement.bindLong(8, entity.id)
      }
    }
    this.__preparedStmtOfUpdateStatus = object : SharedSQLiteStatement(__db) {
      public override fun createQuery(): String {
        val _query: String = "UPDATE equipment SET status = ? WHERE id = ?"
        return _query
      }
    }
  }

  public override suspend fun insertEquipment(equipment: EquipmentEntity): Long =
      CoroutinesRoom.execute(__db, true, object : Callable<Long> {
    public override fun call(): Long {
      __db.beginTransaction()
      try {
        val _result: Long = __insertionAdapterOfEquipmentEntity.insertAndReturnId(equipment)
        __db.setTransactionSuccessful()
        return _result
      } finally {
        __db.endTransaction()
      }
    }
  })

  public override suspend fun deleteEquipment(equipment: EquipmentEntity): Int =
      CoroutinesRoom.execute(__db, true, object : Callable<Int> {
    public override fun call(): Int {
      var _total: Int = 0
      __db.beginTransaction()
      try {
        _total += __deletionAdapterOfEquipmentEntity.handle(equipment)
        __db.setTransactionSuccessful()
        return _total
      } finally {
        __db.endTransaction()
      }
    }
  })

  public override suspend fun updateEquipment(equipment: EquipmentEntity): Int =
      CoroutinesRoom.execute(__db, true, object : Callable<Int> {
    public override fun call(): Int {
      var _total: Int = 0
      __db.beginTransaction()
      try {
        _total += __updateAdapterOfEquipmentEntity.handle(equipment)
        __db.setTransactionSuccessful()
        return _total
      } finally {
        __db.endTransaction()
      }
    }
  })

  public override suspend fun updateStatus(id: Long, status: String): Int =
      CoroutinesRoom.execute(__db, true, object : Callable<Int> {
    public override fun call(): Int {
      val _stmt: SupportSQLiteStatement = __preparedStmtOfUpdateStatus.acquire()
      var _argIndex: Int = 1
      _stmt.bindString(_argIndex, status)
      _argIndex = 2
      _stmt.bindLong(_argIndex, id)
      try {
        __db.beginTransaction()
        try {
          val _result: Int = _stmt.executeUpdateDelete()
          __db.setTransactionSuccessful()
          return _result
        } finally {
          __db.endTransaction()
        }
      } finally {
        __preparedStmtOfUpdateStatus.release(_stmt)
      }
    }
  })

  public override fun getAllEquipment(): Flow<List<EquipmentEntity>> {
    val _sql: String =
        "SELECT `equipment`.`id` AS `id`, `equipment`.`name` AS `name`, `equipment`.`inventoryNumber` AS `inventoryNumber`, `equipment`.`category` AS `category`, `equipment`.`condition` AS `condition`, `equipment`.`status` AS `status`, `equipment`.`photoUri` AS `photoUri` FROM equipment ORDER BY name ASC"
    val _statement: RoomSQLiteQuery = acquire(_sql, 0)
    return CoroutinesRoom.createFlow(__db, false, arrayOf("equipment"), object :
        Callable<List<EquipmentEntity>> {
      public override fun call(): List<EquipmentEntity> {
        val _cursor: Cursor = query(__db, _statement, false, null)
        try {
          val _cursorIndexOfId: Int = 0
          val _cursorIndexOfName: Int = 1
          val _cursorIndexOfInventoryNumber: Int = 2
          val _cursorIndexOfCategory: Int = 3
          val _cursorIndexOfCondition: Int = 4
          val _cursorIndexOfStatus: Int = 5
          val _cursorIndexOfPhotoUri: Int = 6
          val _result: MutableList<EquipmentEntity> = ArrayList<EquipmentEntity>(_cursor.getCount())
          while (_cursor.moveToNext()) {
            val _item: EquipmentEntity
            val _tmpId: Long
            _tmpId = _cursor.getLong(_cursorIndexOfId)
            val _tmpName: String
            _tmpName = _cursor.getString(_cursorIndexOfName)
            val _tmpInventoryNumber: String
            _tmpInventoryNumber = _cursor.getString(_cursorIndexOfInventoryNumber)
            val _tmpCategory: String
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory)
            val _tmpCondition: String
            _tmpCondition = _cursor.getString(_cursorIndexOfCondition)
            val _tmpStatus: String
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus)
            val _tmpPhotoUri: String?
            if (_cursor.isNull(_cursorIndexOfPhotoUri)) {
              _tmpPhotoUri = null
            } else {
              _tmpPhotoUri = _cursor.getString(_cursorIndexOfPhotoUri)
            }
            _item =
                EquipmentEntity(_tmpId,_tmpName,_tmpInventoryNumber,_tmpCategory,_tmpCondition,_tmpStatus,_tmpPhotoUri)
            _result.add(_item)
          }
          return _result
        } finally {
          _cursor.close()
        }
      }

      protected fun finalize() {
        _statement.release()
      }
    })
  }

  public override fun getEquipmentById(id: Long): Flow<EquipmentEntity?> {
    val _sql: String = "SELECT * FROM equipment WHERE id = ?"
    val _statement: RoomSQLiteQuery = acquire(_sql, 1)
    var _argIndex: Int = 1
    _statement.bindLong(_argIndex, id)
    return CoroutinesRoom.createFlow(__db, false, arrayOf("equipment"), object :
        Callable<EquipmentEntity?> {
      public override fun call(): EquipmentEntity? {
        val _cursor: Cursor = query(__db, _statement, false, null)
        try {
          val _cursorIndexOfId: Int = getColumnIndexOrThrow(_cursor, "id")
          val _cursorIndexOfName: Int = getColumnIndexOrThrow(_cursor, "name")
          val _cursorIndexOfInventoryNumber: Int = getColumnIndexOrThrow(_cursor, "inventoryNumber")
          val _cursorIndexOfCategory: Int = getColumnIndexOrThrow(_cursor, "category")
          val _cursorIndexOfCondition: Int = getColumnIndexOrThrow(_cursor, "condition")
          val _cursorIndexOfStatus: Int = getColumnIndexOrThrow(_cursor, "status")
          val _cursorIndexOfPhotoUri: Int = getColumnIndexOrThrow(_cursor, "photoUri")
          val _result: EquipmentEntity?
          if (_cursor.moveToFirst()) {
            val _tmpId: Long
            _tmpId = _cursor.getLong(_cursorIndexOfId)
            val _tmpName: String
            _tmpName = _cursor.getString(_cursorIndexOfName)
            val _tmpInventoryNumber: String
            _tmpInventoryNumber = _cursor.getString(_cursorIndexOfInventoryNumber)
            val _tmpCategory: String
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory)
            val _tmpCondition: String
            _tmpCondition = _cursor.getString(_cursorIndexOfCondition)
            val _tmpStatus: String
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus)
            val _tmpPhotoUri: String?
            if (_cursor.isNull(_cursorIndexOfPhotoUri)) {
              _tmpPhotoUri = null
            } else {
              _tmpPhotoUri = _cursor.getString(_cursorIndexOfPhotoUri)
            }
            _result =
                EquipmentEntity(_tmpId,_tmpName,_tmpInventoryNumber,_tmpCategory,_tmpCondition,_tmpStatus,_tmpPhotoUri)
          } else {
            _result = null
          }
          return _result
        } finally {
          _cursor.close()
        }
      }

      protected fun finalize() {
        _statement.release()
      }
    })
  }

  public override suspend fun getEquipmentByIdDirect(id: Long): EquipmentEntity? {
    val _sql: String = "SELECT * FROM equipment WHERE id = ?"
    val _statement: RoomSQLiteQuery = acquire(_sql, 1)
    var _argIndex: Int = 1
    _statement.bindLong(_argIndex, id)
    val _cancellationSignal: CancellationSignal? = createCancellationSignal()
    return execute(__db, false, _cancellationSignal, object : Callable<EquipmentEntity?> {
      public override fun call(): EquipmentEntity? {
        val _cursor: Cursor = query(__db, _statement, false, null)
        try {
          val _cursorIndexOfId: Int = getColumnIndexOrThrow(_cursor, "id")
          val _cursorIndexOfName: Int = getColumnIndexOrThrow(_cursor, "name")
          val _cursorIndexOfInventoryNumber: Int = getColumnIndexOrThrow(_cursor, "inventoryNumber")
          val _cursorIndexOfCategory: Int = getColumnIndexOrThrow(_cursor, "category")
          val _cursorIndexOfCondition: Int = getColumnIndexOrThrow(_cursor, "condition")
          val _cursorIndexOfStatus: Int = getColumnIndexOrThrow(_cursor, "status")
          val _cursorIndexOfPhotoUri: Int = getColumnIndexOrThrow(_cursor, "photoUri")
          val _result: EquipmentEntity?
          if (_cursor.moveToFirst()) {
            val _tmpId: Long
            _tmpId = _cursor.getLong(_cursorIndexOfId)
            val _tmpName: String
            _tmpName = _cursor.getString(_cursorIndexOfName)
            val _tmpInventoryNumber: String
            _tmpInventoryNumber = _cursor.getString(_cursorIndexOfInventoryNumber)
            val _tmpCategory: String
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory)
            val _tmpCondition: String
            _tmpCondition = _cursor.getString(_cursorIndexOfCondition)
            val _tmpStatus: String
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus)
            val _tmpPhotoUri: String?
            if (_cursor.isNull(_cursorIndexOfPhotoUri)) {
              _tmpPhotoUri = null
            } else {
              _tmpPhotoUri = _cursor.getString(_cursorIndexOfPhotoUri)
            }
            _result =
                EquipmentEntity(_tmpId,_tmpName,_tmpInventoryNumber,_tmpCategory,_tmpCondition,_tmpStatus,_tmpPhotoUri)
          } else {
            _result = null
          }
          return _result
        } finally {
          _cursor.close()
          _statement.release()
        }
      }
    })
  }

  public companion object {
    @JvmStatic
    public fun getRequiredConverters(): List<Class<*>> = emptyList()
  }
}
