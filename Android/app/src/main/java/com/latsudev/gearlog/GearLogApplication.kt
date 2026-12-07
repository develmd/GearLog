package com.latsudev.gearlog

import android.app.Application
import com.latsudev.gearlog.data.db.GearLogDatabase
import com.latsudev.gearlog.data.repository.GearLogRepository

class GearLogApplication : Application() {

    val database: GearLogDatabase by lazy {
        GearLogDatabase.getDatabase(this)
    }

    val repository: GearLogRepository by lazy {
        GearLogRepository(database)
    }
}
