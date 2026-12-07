package com.latsudev.gearlog.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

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
