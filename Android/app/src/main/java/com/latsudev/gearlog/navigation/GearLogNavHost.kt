package com.latsudev.gearlog.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.latsudev.gearlog.ui.screens.catalog.CatalogScreen
import com.latsudev.gearlog.ui.screens.detail.DetailScreen
import com.latsudev.gearlog.ui.screens.form.FormScreen
import com.latsudev.gearlog.ui.screens.issue.IssueScreen

@Composable
fun GearLogNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Catalog.route
    ) {
        composable(route = Screen.Catalog.route) {
            CatalogScreen(
                onItemClick = { equipmentId ->
                    navController.navigate(Screen.Detail.createRoute(equipmentId))
                },
                onAddClick = {
                    navController.navigate(Screen.Form.createRoute(null))
                }
            )
        }

        composable(
            route = Screen.Detail.ROUTE_PATTERN,
            arguments = listOf(navArgument("equipmentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val equipmentId = backStackEntry.arguments?.getString("equipmentId") ?: ""
            DetailScreen(
                equipmentId = equipmentId,
                onBackClick = { navController.popBackStack() },
                onEditClick = { id ->
                    navController.navigate(Screen.Form.createRoute(id))
                },
                onIssueClick = { id ->
                    navController.navigate(Screen.Issue.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.Form.ROUTE_PATTERN,
            arguments = listOf(navArgument("equipmentId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) {
            FormScreen(
                onBackClick = { navController.popBackStack() },
                onSaved = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Issue.ROUTE_PATTERN,
            arguments = listOf(navArgument("equipmentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val equipmentId = backStackEntry.arguments?.getString("equipmentId") ?: ""
            IssueScreen(
                equipmentId = equipmentId,
                onBackClick = { navController.popBackStack() },
                onDone = {
                    navController.popBackStack()
                }
            )
        }
    }
}
