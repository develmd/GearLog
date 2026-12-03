package com.latsudev.gearlog.domain.model

data class Equipment(
    val id: String,
    val name: String,
    val category: EquipmentCategory,
    val inventoryNumber: String,
    val serialNumber: String,
    val condition: EquipmentCondition,
    val status: EquipmentStatus,
    val location: String,
    val responsiblePerson: String?,
    val purchaseDate: String,
    val notes: String?
)
