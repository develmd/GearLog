package com.latsudev.gearlog.navigation

sealed class Screen(val route: String) {
    object Catalog : Screen("catalog")

    object Detail : Screen("detail/{equipmentId}") {
        fun createRoute(equipmentId: Long) = "detail/$equipmentId"
    }

    object EquipmentForm : Screen("equipment_form?equipmentId={equipmentId}") {
        fun createRoute(equipmentId: Long? = null): String {
            return if (equipmentId != null && equipmentId > 0) {
                "equipment_form?equipmentId=$equipmentId"
            } else {
                "equipment_form"
            }
        }
    }

    object IssueForm : Screen("issue_form/{equipmentId}") {
        fun createRoute(equipmentId: Long) = "issue_form/$equipmentId"
    }
}
