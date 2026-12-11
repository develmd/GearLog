package com.latsudev.gearlog.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "equipment")
data class EquipmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val inventoryNumber: String,
    val category: String,
    val condition: String,
    val status: String = STATUS_AVAILABLE,
    val photoUri: String? = null
) {
    companion object {
        const val CATEGORY_LAPTOP = "ноутбук"
        const val CATEGORY_PROJECTOR = "проектор"
        const val CATEGORY_TOOL = "инструмент"
        const val CATEGORY_MEASURING_DEVICE = "измерительный прибор"
        const val CATEGORY_OTHER = "другое"

        val CATEGORIES = listOf(
            CATEGORY_LAPTOP,
            CATEGORY_PROJECTOR,
            CATEGORY_TOOL,
            CATEGORY_MEASURING_DEVICE,
            CATEGORY_OTHER
        )

        const val CONDITION_GOOD = "исправно"
        const val CONDITION_DAMAGED = "имеются повреждения"
        const val CONDITION_NEEDS_SERVICE = "требуется обслуживание"

        val CONDITIONS = listOf(
            CONDITION_GOOD,
            CONDITION_DAMAGED,
            CONDITION_NEEDS_SERVICE
        )

        const val STATUS_AVAILABLE = "доступно"
        const val STATUS_ISSUED = "выдано"
        const val STATUS_MAINTENANCE = "на обслуживании"

        val STATUSES = listOf(
            STATUS_AVAILABLE,
            STATUS_ISSUED,
            STATUS_MAINTENANCE
        )
    }
}

@Entity(
    tableName = "operations",
    foreignKeys = [
        ForeignKey(
            entity = EquipmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["equipmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["equipmentId"])
    ]
)
data class OperationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val equipmentId: Long,
    val recipient: String,
    val issueDate: Long,
    val plannedReturnDate: Long,
    val actualReturnDate: Long? = null
)
