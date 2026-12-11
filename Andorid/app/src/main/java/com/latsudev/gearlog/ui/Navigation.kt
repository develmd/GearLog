package com.latsudev.gearlog.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.latsudev.gearlog.viewmodel.DetailViewModel
import com.latsudev.gearlog.viewmodel.EquipmentFormViewModel
import com.latsudev.gearlog.viewmodel.IssueFormViewModel

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = "catalog") {
        composable("catalog") { // 1. Главный экран со списком оборудования
            CatalogScreen(
                viewModel = viewModel(),
                onNavigateToDetail = { id -> // Переход в детали по ID
                    navController.navigate("detail/$id")
                },
                onNavigateToAddEquipment = { // Переход на добавление нового
                    navController.navigate("equipment_form")
                }
            )
        }
        composable( // 2. Экран деталей (требует ID оборудования)
            route = "detail/{equipmentId}",
            arguments = listOf(navArgument("equipmentId") { type = NavType.LongType })
        ) { backStackEntry -> // Достаём ID из маршрута
            val arguments = backStackEntry.arguments
            val id = if (arguments != null) arguments.getLong("equipmentId") else 0L
            val viewModel: DetailViewModel = viewModel()
            LaunchedEffect(id) { // Загружаем данные по ID
                viewModel.load(id)
            }

            EquipmentDetailScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack() // Назад
                },
                onNavigateToEdit = { editId -> // В редактирование
                    navController.navigate("equipment_form?equipmentId=$editId")
                },
                onNavigateToIssue = { issueId -> // В выдачу
                    navController.navigate("issue_form/$issueId")
                }
            )
        }
        composable( // 3. Экран добавления / редактирования
            route = "equipment_form?equipmentId={equipmentId}",
            arguments = listOf(
                navArgument("equipmentId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { backStackEntry ->
            val arguments = backStackEntry.arguments
            val id = if (arguments != null) arguments.getLong("equipmentId") else 0L
            val viewModel: EquipmentFormViewModel = viewModel()
            LaunchedEffect(id) { viewModel.load(id) } // Загружаем данные, если редактируем

            EquipmentFormScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack() // Назад
                }
            )
        }
        composable( // 4. Экран выдачи оборудования (требует ID)
            route = "issue_form/{equipmentId}",
            arguments = listOf(navArgument("equipmentId") { type = NavType.LongType })
        ) { backStackEntry ->
            val arguments = backStackEntry.arguments
            val id = if (arguments != null) arguments.getLong("equipmentId") else 0L
            val viewModel: IssueFormViewModel = viewModel()
            LaunchedEffect(id) { viewModel.load(id) } // Загружаем данные по ID

            IssueFormScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack() // Назад
                }
            )
        }
    }
}
