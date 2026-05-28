package com.accesibilidad.accesibiliapp

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.accesibilidad.accesibiliapp.ui.theme.AccesibiliAppTheme
import com.accesibilidad.accesibiliapp.vistas.camera.CameraDetectionScreen
import com.accesibilidad.accesibiliapp.vistas.curation.BoundingBoxCurationScreen
import com.accesibilidad.accesibiliapp.vistas.report.details.ReportDetailsScreen
import com.accesibilidad.accesibiliapp.vistas.report.list.ReportListScreen
import com.accesibilidad.accesibiliapp.vistas.project.list.ProjectListScreen
import com.accesibilidad.accesibiliapp.vistas.review.HeuristicReviewScreen
import com.accesibilidad.accesibiliapp.vistas.project.evaluation.GraphEvaluationScreen
import com.accesibilidad.accesibiliapp.vistas.settings.HeuristicListScreen
import com.accesibilidad.accesibiliapp.vistas.common.WebPreviewScreen
import com.accesibilidad.accesibiliapp.vistas.common.Web3DPreviewScreen
import com.accesibilidad.accesibiliapp.vistas.common.recording.WebPreviewRecordingScreen
import com.accesibilidad.accesibiliapp.vistas.common.recording.WebPreviewCurationScreen
import com.accesibilidad.accesibiliapp.vistas.unifiedreport.UnifiedReportListScreen
import dagger.hilt.android.AndroidEntryPoint


/**
 * Main activity for the AccesibiliApp.
 * Handles navigation and the main entry point of the application.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Mantener la pantalla encendida
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        setContent {
            AccesibiliAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Screen()
                }
            }
        }
    }
}

@Composable
fun Screen() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "projectList"
    ) {
        // Vista de Proyectos agrupados por Categorías
        composable("projectList") {
            ProjectListScreen(navController = navController)
        }

        // Pantalla intermedia de grabación para WebView
        composable(
            route = "webPreviewRecording?projectId={projectId}",
            arguments = listOf(
                navArgument("projectId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: -1L
            WebPreviewRecordingScreen(
                navController = navController,
                projectId = projectId
            )
        }

        // Pantalla de curación de objetos grabados
        composable(
            route = "webPreviewCuration?projectId={projectId}",
            arguments = listOf(
                navArgument("projectId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: -1L
            WebPreviewCurationScreen(
                navController = navController,
                projectId = projectId
            )
        }

        // WebView para el editor Svelte
        composable(
            route = "webPreview?projectId={projectId}",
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
                    navController.navigate("web3DPreview?projectId=$id")
                }
            )
        }

        // WebView para la visualización 3D interactiva
        composable(
            route = "web3DPreview?projectId={projectId}&unifiedReportId={unifiedReportId}",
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
                        navController.navigate("projectList") {
                            popUpTo("projectList") { inclusive = true }
                        }
                    } else {
                        navController.navigate("graphEvaluation/$id")
                    }
                }
            )
        }

        // Lista de reportes unificados
        composable("unifiedReportList") {
            UnifiedReportListScreen(navController = navController)
        }


        // Evaluación por Grafos
        composable(
            route = "graphEvaluation/{projectId}",
            arguments = listOf(
                navArgument("projectId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: -1L
            GraphEvaluationScreen(
                navController = navController,
                projectId = projectId
            )
        }

        // Lista de reportes (Legacy)
        composable("reports") {
            ReportListScreen(navController = navController)
        }

        // Menú de heurísticas
        composable("heuristicMenu") {
            HeuristicListScreen(navController = navController)
        }

        // Detección desde cámara
        composable("cameraDetection") {
            CameraDetectionScreen(navController = navController)
        }

        // Curación de bounding boxes
        composable("boundingBoxCuration") {
            BoundingBoxCurationScreen(navController = navController)
        }

        // Revisión de heurísticas
        composable("heuristicReviewScreen") {
            HeuristicReviewScreen(navController = navController)
        }

        // Detalles de reporte (Argumento obligatorio)
        composable(
            route = "reports/{reportId}",
            arguments = listOf(
                navArgument("reportId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getLong("reportId") ?: -1L
            ReportDetailsScreen(navController = navController)
        }
    }
}
