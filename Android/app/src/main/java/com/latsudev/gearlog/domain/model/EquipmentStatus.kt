package com.latsudev.gearlog.domain.model

enum class EquipmentStatus(val displayName: String) {
    AVAILABLE("В наличии"),
    ISSUED("Выдано"),
    MAINTENANCE("На обслуживании"),
    WRITTEN_OFF("Списано")
}
