package com.latsudev.gearlog

import android.app.Application
import com.latsudev.gearlog.data.db.EquipmentRepository
import com.latsudev.gearlog.data.db.GearLogDatabase

class GearLogApplication : Application() {
    val database: GearLogDatabase by lazy {
        GearLogDatabase.getDatabase(this)
    }

    val repository: EquipmentRepository by lazy {
        EquipmentRepository(database)
    }
}
