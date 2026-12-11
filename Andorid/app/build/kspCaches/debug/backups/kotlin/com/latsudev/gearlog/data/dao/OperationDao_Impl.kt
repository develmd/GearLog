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
import androidx.room.util.createCancellationSignal
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.query
import androidx.sqlite.db.SupportSQLiteStatement
import com.latsudev.gearlog.`data`.entity.OperationEntity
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
public class OperationDao_Impl(
  __db: RoomDatabase,
) : OperationDao {
  private val __db: RoomDatabase

  private val __insertionAdapterOfOperationEntity: EntityInsertionAdapter<OperationEntity>

  private val __updateAdapterOfOperationEntity: EntityDeletionOrUpdateAdapter<OperationEntity>
  init {
    this.__db = __db
    this.__insertionAdapterOfOperationEntity = object :
        EntityInsertionAdapter<OperationEntity>(__db) {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `operations` (`id`,`equipmentId`,`recipient`,`issueDate`,`plannedReturnDate`,`actualReturnDate`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SupportSQLiteStatement, entity: OperationEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.equipmentId)
        statement.bindString(3, entity.recipient)
        statement.bindLong(4, entity.issueDate)
        statement.bindLong(5, entity.plannedReturnDate)
        val _tmpActualReturnDate: Long? = entity.actualReturnDate
        if (_tmpActualReturnDate == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpActualReturnDate)
        }
      }
    }
    this.__updateAdapterOfOperationEntity = object :
        EntityDeletionOrUpdateAdapter<OperationEntity>(__db) {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `operations` SET `id` = ?,`equipmentId` = ?,`recipient` = ?,`issueDate` = ?,`plannedReturnDate` = ?,`actualReturnDate` = ? WHERE `id` = ?"

      protected override fun bind(statement: SupportSQLiteStatement, entity: OperationEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.equipmentId)
        statement.bindString(3, entity.recipient)
        statement.bindLong(4, entity.issueDate)
        statement.bindLong(5, entity.plannedReturnDate)
        val _tmpActualReturnDate: Long? = entity.actualReturnDate
        if (_tmpActualReturnDate == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpActualReturnDate)
        }
        statement.bindLong(7, entity.id)
      }
    }
  }

  public override suspend fun insertOperation(operation: OperationEntity): Long =
      CoroutinesRoom.execute(__db, true, object : Callable<Long> {
    public override fun call(): Long {
      __db.beginTransaction()
      try {
        val _result: Long = __insertionAdapterOfOperationEntity.insertAndReturnId(operation)
        __db.setTransactionSuccessful()
        return _result
      } finally {
        __db.endTransaction()
      }
    }
  })

  public override suspend fun updateOperation(operation: OperationEntity): Int =
      CoroutinesRoom.execute(__db, true, object : Callable<Int> {
    public override fun call(): Int {
      var _total: Int = 0
      __db.beginTransaction()
      try {
        _total += __updateAdapterOfOperationEntity.handle(operation)
        __db.setTransactionSuccessful()
        return _total
      } finally {
        __db.endTransaction()
      }
    }
  })

  public override fun getOperationsForEquipment(equipmentId: Long): Flow<List<OperationEntity>> {
    val _sql: String = "SELECT * FROM operations WHERE equipmentId = ? ORDER BY issueDate DESC"
    val _statement: RoomSQLiteQuery = acquire(_sql, 1)
    var _argIndex: Int = 1
    _statement.bindLong(_argIndex, equipmentId)
    return CoroutinesRoom.createFlow(__db, false, arrayOf("operations"), object :
        Callable<List<OperationEntity>> {
      public override fun call(): List<OperationEntity> {
        val _cursor: Cursor = query(__db, _statement, false, null)
        try {
          val _cursorIndexOfId: Int = getColumnIndexOrThrow(_cursor, "id")
          val _cursorIndexOfEquipmentId: Int = getColumnIndexOrThrow(_cursor, "equipmentId")
          val _cursorIndexOfRecipient: Int = getColumnIndexOrThrow(_cursor, "recipient")
          val _cursorIndexOfIssueDate: Int = getColumnIndexOrThrow(_cursor, "issueDate")
          val _cursorIndexOfPlannedReturnDate: Int = getColumnIndexOrThrow(_cursor,
              "plannedReturnDate")
          val _cursorIndexOfActualReturnDate: Int = getColumnIndexOrThrow(_cursor,
              "actualReturnDate")
          val _result: MutableList<OperationEntity> = ArrayList<OperationEntity>(_cursor.getCount())
          while (_cursor.moveToNext()) {
            val _item: OperationEntity
            val _tmpId: Long
            _tmpId = _cursor.getLong(_cursorIndexOfId)
            val _tmpEquipmentId: Long
            _tmpEquipmentId = _cursor.getLong(_cursorIndexOfEquipmentId)
            val _tmpRecipient: String
            _tmpRecipient = _cursor.getString(_cursorIndexOfRecipient)
            val _tmpIssueDate: Long
            _tmpIssueDate = _cursor.getLong(_cursorIndexOfIssueDate)
            val _tmpPlannedReturnDate: Long
            _tmpPlannedReturnDate = _cursor.getLong(_cursorIndexOfPlannedReturnDate)
            val _tmpActualReturnDate: Long?
            if (_cursor.isNull(_cursorIndexOfActualReturnDate)) {
              _tmpActualReturnDate = null
            } else {
              _tmpActualReturnDate = _cursor.getLong(_cursorIndexOfActualReturnDate)
            }
            _item =
                OperationEntity(_tmpId,_tmpEquipmentId,_tmpRecipient,_tmpIssueDate,_tmpPlannedReturnDate,_tmpActualReturnDate)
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

  public override suspend fun getActiveOperationForEquipment(equipmentId: Long): OperationEntity? {
    val _sql: String =
        "SELECT * FROM operations WHERE equipmentId = ? AND actualReturnDate IS NULL ORDER BY issueDate DESC LIMIT 1"
    val _statement: RoomSQLiteQuery = acquire(_sql, 1)
    var _argIndex: Int = 1
    _statement.bindLong(_argIndex, equipmentId)
    val _cancellationSignal: CancellationSignal? = createCancellationSignal()
    return execute(__db, false, _cancellationSignal, object : Callable<OperationEntity?> {
      public override fun call(): OperationEntity? {
        val _cursor: Cursor = query(__db, _statement, false, null)
        try {
          val _cursorIndexOfId: Int = getColumnIndexOrThrow(_cursor, "id")
          val _cursorIndexOfEquipmentId: Int = getColumnIndexOrThrow(_cursor, "equipmentId")
          val _cursorIndexOfRecipient: Int = getColumnIndexOrThrow(_cursor, "recipient")
          val _cursorIndexOfIssueDate: Int = getColumnIndexOrThrow(_cursor, "issueDate")
          val _cursorIndexOfPlannedReturnDate: Int = getColumnIndexOrThrow(_cursor,
              "plannedReturnDate")
          val _cursorIndexOfActualReturnDate: Int = getColumnIndexOrThrow(_cursor,
              "actualReturnDate")
          val _result: OperationEntity?
          if (_cursor.moveToFirst()) {
            val _tmpId: Long
            _tmpId = _cursor.getLong(_cursorIndexOfId)
            val _tmpEquipmentId: Long
            _tmpEquipmentId = _cursor.getLong(_cursorIndexOfEquipmentId)
            val _tmpRecipient: String
            _tmpRecipient = _cursor.getString(_cursorIndexOfRecipient)
            val _tmpIssueDate: Long
            _tmpIssueDate = _cursor.getLong(_cursorIndexOfIssueDate)
            val _tmpPlannedReturnDate: Long
            _tmpPlannedReturnDate = _cursor.getLong(_cursorIndexOfPlannedReturnDate)
            val _tmpActualReturnDate: Long?
            if (_cursor.isNull(_cursorIndexOfActualReturnDate)) {
              _tmpActualReturnDate = null
            } else {
              _tmpActualReturnDate = _cursor.getLong(_cursorIndexOfActualReturnDate)
            }
            _result =
                OperationEntity(_tmpId,_tmpEquipmentId,_tmpRecipient,_tmpIssueDate,_tmpPlannedReturnDate,_tmpActualReturnDate)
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
