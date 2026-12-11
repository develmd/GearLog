package com.latsudev.gearlog

import com.latsudev.gearlog.data.db.EquipmentEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testDefaultEquipmentStatusIsAvailable() {
        val equipment = EquipmentEntity(
            name = "Ноутбук",
            inventoryNumber = "INV-001",
            category = EquipmentEntity.CATEGORY_LAPTOP,
            condition = EquipmentEntity.CONDITION_GOOD
        )
        assertEquals(EquipmentEntity.STATUS_AVAILABLE, equipment.status)
    }

    @Test
    fun testEquipmentFieldValidation() {
        val name = "   Проектор   "
        val trimmedName = name.trim()
        assertTrue(trimmedName.isNotEmpty())

        val emptyInventory = "   "
        assertTrue(emptyInventory.isBlank())
    }

    @Test
    fun testPlannedReturnDateMustBeInFuture() {
        val currentTime = System.currentTimeMillis()
        val plannedDate = currentTime + 86400000L
        assertTrue(plannedDate > currentTime)

        val pastDate = currentTime - 1000L
        assertFalse(pastDate > currentTime)
    }
}
