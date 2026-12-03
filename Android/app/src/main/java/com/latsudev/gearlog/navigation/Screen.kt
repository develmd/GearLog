package com.latsudev.gearlog.navigation

sealed interface Screen {
    val route: String

    object Catalog : Screen {
        override val route = "catalog"
    }

    data class Detail(val equipmentId: String) : Screen {
        override val route = "detail/$equipmentId"
        companion object {
            const val ROUTE_PATTERN = "detail/{equipmentId}"
            fun createRoute(equipmentId: String) = "detail/$equipmentId"
        }
    }

    data class Form(val equipmentId: String? = null) : Screen {
        override val route = if (equipmentId != null) "form?equipmentId=$equipmentId" else "form"
        companion object {
            const val ROUTE_PATTERN = "form?equipmentId={equipmentId}"
            fun createRoute(equipmentId: String?) = if (equipmentId != null) "form?equipmentId=$equipmentId" else "form"
        }
    }

    data class Issue(val equipmentId: String) : Screen {
        override val route = "issue/$equipmentId"
        companion object {
            const val ROUTE_PATTERN = "issue/{equipmentId}"
            fun createRoute(equipmentId: String) = "issue/$equipmentId"
        }
    }
}
