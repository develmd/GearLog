package com.latsudev.gearlog.domain.model

enum class OperationType(val displayName: String) {
    ISSUE("Выдача"),
    RETURN("Возврат"),
    MAINTENANCE_START("Начало обслуживания"),
    MAINTENANCE_END("Окончание обслуживания")
}

data class Operation(
    val id: String,
    val equipmentId: String,
    val equipmentName: String,
    val type: OperationType,
    val timestamp: Long,
    val recipientOrMaster: String,
    val notes: String?
)
