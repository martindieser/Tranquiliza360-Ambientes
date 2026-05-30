package com.accesibilidad.accesibiliapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.accesibilidad.accesibiliapp.vistas.curation.CurationScreen
import com.accesibilidad.accesibiliapp.vistas.editor.WebPreviewScreen
import com.accesibilidad.accesibiliapp.vistas.preview.GraphEvaluationScreen
import com.accesibilidad.accesibiliapp.vistas.preview.Web3DPreviewScreen
import com.accesibilidad.accesibiliapp.vistas.recording.WebPreviewRecordingScreen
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
                onNavigateToCapture = {
                    navController.navigate(AppRoute.WebPreviewRecording.route)
                },
                onNavigateTo3DPreview = { reportId ->
                    navController.navigate(AppRoute.Web3DPreview.createRoute(-1L, reportId))
                }
            )
        }

        composable(
            route = AppRoute.WebPreviewRecording.route,
            arguments = listOf(
                navArgument("projectId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: -1L
            WebPreviewRecordingScreen(
                projectId = projectId,
                onNavigateToCuration = { id ->
                    navController.navigate(AppRoute.WebPreviewCuration.createRoute(id)) {
                        popUpTo(AppRoute.WebPreviewRecording.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = AppRoute.WebPreviewCuration.route,
            arguments = listOf(
                navArgument("projectId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: -1L
            CurationScreen(
                projectId = projectId,
                onNavigateToWebPreview = { id ->
                    navController.navigate(AppRoute.WebPreview.createRoute(id)) {
                        popUpTo(AppRoute.WebPreviewCuration.route) { inclusive = true }
                    }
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
                navArgument("unifiedReportId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: -1L
            val unifiedReportIdStr = backStackEntry.arguments?.getString("unifiedReportId")
            val unifiedReportId = unifiedReportIdStr?.toLongOrNull()
            
            Web3DPreviewScreen(
                projectId = projectId,
                unifiedReportId = unifiedReportId,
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

        composable(
            route = AppRoute.GraphEvaluation.route,
            arguments = listOf(
                navArgument("projectId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: -1L
            GraphEvaluationScreen(
                projectId = projectId,
                onNavigateToReport = { reportId ->
                    navController.navigate(AppRoute.ReportDetail.createRoute(reportId)) {
                        popUpTo(AppRoute.ProjectList.route)
                    }
                }
            )
        }

        composable(AppRoute.HeuristicMenu.route) {
            HeuristicListScreen()
        }
    }
}
