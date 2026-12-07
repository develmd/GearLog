package com.latsudev.gearlog.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.latsudev.gearlog.data.repository.GearLogRepository
import com.latsudev.gearlog.ui.screens.CatalogScreen
import com.latsudev.gearlog.ui.screens.EquipmentDetailScreen
import com.latsudev.gearlog.ui.screens.EquipmentFormScreen
import com.latsudev.gearlog.ui.screens.IssueFormScreen
import com.latsudev.gearlog.viewmodel.CatalogViewModel
import com.latsudev.gearlog.viewmodel.DetailViewModel
import com.latsudev.gearlog.viewmodel.EquipmentFormViewModel
import com.latsudev.gearlog.viewmodel.IssueFormViewModel

@Composable
fun AppNavigation(
    repository: GearLogRepository,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Catalog.route
    ) {
        composable(Screen.Catalog.route) {
            val viewModel: CatalogViewModel = viewModel(
                factory = CatalogViewModel.Factory(repository)
            )

            CatalogScreen(
                viewModel = viewModel,
                onNavigateToDetail = { equipmentId ->
                    navController.navigate(Screen.Detail.createRoute(equipmentId))
                },
                onNavigateToAddEquipment = {
                    navController.navigate(Screen.EquipmentForm.createRoute(null))
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("equipmentId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val equipmentId = backStackEntry.arguments?.getLong("equipmentId") ?: 0L
            val viewModel: DetailViewModel = viewModel(
                factory = DetailViewModel.Factory(equipmentId, repository)
            )

            EquipmentDetailScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.EquipmentForm.createRoute(id))
                },
                onNavigateToIssue = { id ->
                    navController.navigate(Screen.IssueForm.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.EquipmentForm.route,
            arguments = listOf(
                navArgument("equipmentId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { backStackEntry ->
            val equipmentIdArg = backStackEntry.arguments?.getLong("equipmentId")
            val equipmentId = if (equipmentIdArg != null && equipmentIdArg > 0) equipmentIdArg else null

            val viewModel: EquipmentFormViewModel = viewModel(
                factory = EquipmentFormViewModel.Factory(equipmentId, repository)
            )

            EquipmentFormScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.IssueForm.route,
            arguments = listOf(
                navArgument("equipmentId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val equipmentId = backStackEntry.arguments?.getLong("equipmentId") ?: 0L
            val viewModel: IssueFormViewModel = viewModel(
                factory = IssueFormViewModel.Factory(equipmentId, repository)
            )

            IssueFormScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
