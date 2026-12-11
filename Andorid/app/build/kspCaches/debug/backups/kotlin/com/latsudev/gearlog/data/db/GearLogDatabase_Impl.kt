package com.latsudev.gearlog.`data`.db

import androidx.room.DatabaseConfiguration
import androidx.room.InvalidationTracker
import androidx.room.RoomDatabase
import androidx.room.RoomOpenHelper
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import com.latsudev.gearlog.`data`.dao.EquipmentDao
import com.latsudev.gearlog.`data`.dao.EquipmentDao_Impl
import com.latsudev.gearlog.`data`.dao.OperationDao
import com.latsudev.gearlog.`data`.dao.OperationDao_Impl
import java.lang.Class
import java.util.ArrayList
import java.util.HashMap
import java.util.HashSet
import javax.`annotation`.processing.Generated
import kotlin.Any
import kotlin.Boolean
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.Set

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION"])
public class GearLogDatabase_Impl : GearLogDatabase() {
  private val _equipmentDao: Lazy<EquipmentDao> = lazy {
    EquipmentDao_Impl(this)
  }


  private val _operationDao: Lazy<OperationDao> = lazy {
    OperationDao_Impl(this)
  }


  protected override fun createOpenHelper(config: DatabaseConfiguration): SupportSQLiteOpenHelper {
    val _openCallback: SupportSQLiteOpenHelper.Callback = RoomOpenHelper(config, object :
        RoomOpenHelper.Delegate(1) {
      public override fun createAllTables(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `equipment` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `inventoryNumber` TEXT NOT NULL, `category` TEXT NOT NULL, `condition` TEXT NOT NULL, `status` TEXT NOT NULL, `photoUri` TEXT)")
        db.execSQL("CREATE TABLE IF NOT EXISTS `operations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `equipmentId` INTEGER NOT NULL, `recipient` TEXT NOT NULL, `issueDate` INTEGER NOT NULL, `plannedReturnDate` INTEGER NOT NULL, `actualReturnDate` INTEGER, FOREIGN KEY(`equipmentId`) REFERENCES `equipment`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_operations_equipmentId` ON `operations` (`equipmentId`)")
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '3e42f32d66a5dddba90cc4f141c55ec5')")
      }

      public override fun dropAllTables(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS `equipment`")
        db.execSQL("DROP TABLE IF EXISTS `operations`")
        val _callbacks: List<RoomDatabase.Callback>? = mCallbacks
        if (_callbacks != null) {
          for (_callback: RoomDatabase.Callback in _callbacks) {
            _callback.onDestructiveMigration(db)
          }
        }
      }

      public override fun onCreate(db: SupportSQLiteDatabase) {
        val _callbacks: List<RoomDatabase.Callback>? = mCallbacks
        if (_callbacks != null) {
          for (_callback: RoomDatabase.Callback in _callbacks) {
            _callback.onCreate(db)
          }
        }
      }

      public override fun onOpen(db: SupportSQLiteDatabase) {
        mDatabase = db
        db.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(db)
        val _callbacks: List<RoomDatabase.Callback>? = mCallbacks
        if (_callbacks != null) {
          for (_callback: RoomDatabase.Callback in _callbacks) {
            _callback.onOpen(db)
          }
        }
      }

      public override fun onPreMigrate(db: SupportSQLiteDatabase) {
        dropFtsSyncTriggers(db)
      }

      public override fun onPostMigrate(db: SupportSQLiteDatabase) {
      }

      public override fun onValidateSchema(db: SupportSQLiteDatabase):
          RoomOpenHelper.ValidationResult {
        val _columnsEquipment: HashMap<String, TableInfo.Column> =
            HashMap<String, TableInfo.Column>(7)
        _columnsEquipment.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEquipment.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEquipment.put("inventoryNumber", TableInfo.Column("inventoryNumber", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEquipment.put("category", TableInfo.Column("category", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEquipment.put("condition", TableInfo.Column("condition", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEquipment.put("status", TableInfo.Column("status", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsEquipment.put("photoUri", TableInfo.Column("photoUri", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysEquipment: HashSet<TableInfo.ForeignKey> = HashSet<TableInfo.ForeignKey>(0)
        val _indicesEquipment: HashSet<TableInfo.Index> = HashSet<TableInfo.Index>(0)
        val _infoEquipment: TableInfo = TableInfo("equipment", _columnsEquipment,
            _foreignKeysEquipment, _indicesEquipment)
        val _existingEquipment: TableInfo = read(db, "equipment")
        if (!_infoEquipment.equals(_existingEquipment)) {
          return RoomOpenHelper.ValidationResult(false, """
              |equipment(com.latsudev.gearlog.data.entity.EquipmentEntity).
              | Expected:
              |""".trimMargin() + _infoEquipment + """
              |
              | Found:
              |""".trimMargin() + _existingEquipment)
        }
        val _columnsOperations: HashMap<String, TableInfo.Column> =
            HashMap<String, TableInfo.Column>(6)
        _columnsOperations.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOperations.put("equipmentId", TableInfo.Column("equipmentId", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOperations.put("recipient", TableInfo.Column("recipient", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOperations.put("issueDate", TableInfo.Column("issueDate", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsOperations.put("plannedReturnDate", TableInfo.Column("plannedReturnDate", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsOperations.put("actualReturnDate", TableInfo.Column("actualReturnDate", "INTEGER",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysOperations: HashSet<TableInfo.ForeignKey> = HashSet<TableInfo.ForeignKey>(1)
        _foreignKeysOperations.add(TableInfo.ForeignKey("equipment", "CASCADE", "NO ACTION",
            listOf("equipmentId"), listOf("id")))
        val _indicesOperations: HashSet<TableInfo.Index> = HashSet<TableInfo.Index>(1)
        _indicesOperations.add(TableInfo.Index("index_operations_equipmentId", false,
            listOf("equipmentId"), listOf("ASC")))
        val _infoOperations: TableInfo = TableInfo("operations", _columnsOperations,
            _foreignKeysOperations, _indicesOperations)
        val _existingOperations: TableInfo = read(db, "operations")
        if (!_infoOperations.equals(_existingOperations)) {
          return RoomOpenHelper.ValidationResult(false, """
              |operations(com.latsudev.gearlog.data.entity.OperationEntity).
              | Expected:
              |""".trimMargin() + _infoOperations + """
              |
              | Found:
              |""".trimMargin() + _existingOperations)
        }
        return RoomOpenHelper.ValidationResult(true, null)
      }
    }, "3e42f32d66a5dddba90cc4f141c55ec5", "02f7853d9e3259536da8d8e37223809d")
    val _sqliteConfig: SupportSQLiteOpenHelper.Configuration =
        SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build()
    val _helper: SupportSQLiteOpenHelper = config.sqliteOpenHelperFactory.create(_sqliteConfig)
    return _helper
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: HashMap<String, String> = HashMap<String, String>(0)
    val _viewTables: HashMap<String, Set<String>> = HashMap<String, Set<String>>(0)
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "equipment","operations")
  }

  public override fun clearAllTables() {
    super.assertNotMainThread()
    val _db: SupportSQLiteDatabase = super.openHelper.writableDatabase
    val _supportsDeferForeignKeys: Boolean = android.os.Build.VERSION.SDK_INT >=
        android.os.Build.VERSION_CODES.LOLLIPOP
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE")
      }
      super.beginTransaction()
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE")
      }
      _db.execSQL("DELETE FROM `equipment`")
      _db.execSQL("DELETE FROM `operations`")
      super.setTransactionSuccessful()
    } finally {
      super.endTransaction()
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE")
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close()
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM")
      }
    }
  }

  protected override fun getRequiredTypeConverters(): Map<Class<out Any>, List<Class<out Any>>> {
    val _typeConvertersMap: HashMap<Class<out Any>, List<Class<out Any>>> =
        HashMap<Class<out Any>, List<Class<out Any>>>()
    _typeConvertersMap.put(EquipmentDao::class.java, EquipmentDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(OperationDao::class.java, OperationDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecs(): Set<Class<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: HashSet<Class<out AutoMigrationSpec>> =
        HashSet<Class<out AutoMigrationSpec>>()
    return _autoMigrationSpecsSet
  }

  public override
      fun getAutoMigrations(autoMigrationSpecs: Map<Class<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = ArrayList<Migration>()
    return _autoMigrations
  }

  public override fun equipmentDao(): EquipmentDao = _equipmentDao.value

  public override fun operationDao(): OperationDao = _operationDao.value
}
