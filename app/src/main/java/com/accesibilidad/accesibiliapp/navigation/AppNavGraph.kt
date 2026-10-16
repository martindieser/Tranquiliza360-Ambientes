package com.accesibilidad.accesibiliapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.accesibilidad.accesibiliapp.vistas.editor.WebPreviewScreen
import com.accesibilidad.accesibiliapp.vistas.preview.Web3DPreviewScreen
import com.accesibilidad.accesibiliapp.vistas.reports.ProjectListScreen
import com.accesibilidad.accesibiliapp.vistas.settings.HeuristicListScreen

/**
 * Defines the navigation graph and destinations for the application.
 */
@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.ProjectList.route,
        modifier = modifier
    ) {
        composable(AppRoute.ProjectList.route) {
            ProjectListScreen(
                onNavigateTo3DPreview = { projectId ->
                    navController.navigate(AppRoute.Web3DPreview.createRoute(projectId, readOnly = true))
                },
                onNavigateToWebPreview = { projectId ->
                    navController.navigate(AppRoute.WebPreview.createRoute(projectId))
                }
            )
        }

        composable(
            route = AppRoute.WebPreview.route,
            arguments = listOf(
                navArgument("projectId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: -1L
            WebPreviewScreen(
                projectId = projectId,
                onNavigateNext = { id ->
                    navController.navigate(AppRoute.Web3DPreview.createRoute(id))
                }
            )
        }

        composable(
            route = AppRoute.Web3DPreview.route,
            arguments = listOf(
                navArgument("projectId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument("readOnly") {
                    type = NavType.StringType // Usamos String porque Boolean a veces da problemas en query params
                    defaultValue = "false"
                }
            )
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: -1L
            val readOnly = backStackEntry.arguments?.getString("readOnly")?.toBoolean() ?: false

            Web3DPreviewScreen(
                projectId = projectId,
                readOnly = readOnly,
                onNavigateNext = { id ->

                    if (id == -1L) {
                        navController.navigate(AppRoute.ProjectList.route) {
                            popUpTo(AppRoute.ProjectList.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(AppRoute.GraphEvaluation.createRoute(id))
                    }
                }
            )
        }


        composable(AppRoute.HeuristicMenu.route) {
            HeuristicListScreen()
        }
    }
}
