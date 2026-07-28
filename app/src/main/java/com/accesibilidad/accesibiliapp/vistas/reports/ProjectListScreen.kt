package com.accesibilidad.accesibiliapp.vistas.reports

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.accesibilidad.accesibiliapp.data.entity.CategoryEntity
import com.accesibilidad.accesibiliapp.data.entity.ProjectWithIssues
import com.accesibilidad.accesibiliapp.vistas.common.AppLoader
import com.accesibilidad.accesibiliapp.vistas.template.ListScreenScaffold
import com.accesibilidad.accesibiliapp.vistas.reports.components.AddCategoryDialog
import com.accesibilidad.accesibiliapp.vistas.reports.components.CategoryItem
import com.accesibilidad.accesibiliapp.vistas.reports.components.DeleteCategoryDialog
import com.accesibilidad.accesibiliapp.vistas.reports.components.DeleteReportDialog
import com.accesibilidad.accesibiliapp.vistas.reports.components.RenameCategoryDialog
import com.accesibilidad.accesibiliapp.vistas.reports.components.ProjectItem
import com.accesibilidad.accesibiliapp.vistas.reports.components.CaptureSourceDialog

@Composable
fun ProjectListScreen(
    onNavigateToCapture: () -> Unit,
    onNavigateTo3DPreview: (Long) -> Unit,
    onNavigateToWebPreview: (Long) -> Unit,
    viewModel: ProjectListViewModel = hiltViewModel()
) {
    val categories by viewModel.categoriesToShow.collectAsState()
    val projects by viewModel.projectsToShow.collectAsState()
    val currentCategory by viewModel.currentCategory.collectAsState()
    val canNavigateBack by viewModel.canNavigateBack.collectAsState()

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf<CategoryEntity?>(null) }
    var showDeleteDialog by remember { mutableStateOf<CategoryEntity?>(null) }
    var showDeleteProjectDialog by remember { mutableStateOf<ProjectWithIssues?>(null) }
    var showCaptureSourceDialog by remember { mutableStateOf(false) }
    var showLocalLoader by remember { mutableStateOf(false) }

    BackHandler(enabled = canNavigateBack) {
        viewModel.navigateBack()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ListScreenScaffold(
            title = if (canNavigateBack) currentCategory?.name ?: "Accesibilidad" else "Proyectos",
            isEmpty = categories.isEmpty() && projects.isEmpty(),
            emptyMessage = "No hay nada aquí todavía.\nCrea una categoría o empieza una captura.",
            onBack = if (canNavigateBack) { { viewModel.navigateBack() } } else null,
            actions = {
                IconButton(onClick = { showAddCategoryDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.CreateNewFolder,
                        contentDescription = "Nueva categoría"
                    )
                }
                IconButton(onClick = {
                    showCaptureSourceDialog = true
                }) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Opciones de entrada"
                    )
                }
            }
        ) {
            // Categorías
            items(categories, key = { "cat_${it.id}" }) { category ->
                CategoryItem(
                    category = category,
                    score = null,
                    onClick = { viewModel.navigateToCategory(category.id) },
                    onRename = { showRenameDialog = it },
                    onDelete = { showDeleteDialog = it }
                )
            }

            // Proyectos (que incluyen sus incidencias)
            items(projects, key = { "proj_${it.project.id}" }) { projectWithIssues ->
                ProjectItem(
                    projectWithIssues = projectWithIssues,
                    onClick = {
                        onNavigateTo3DPreview(projectWithIssues.project.id)
                    },
                    onDelete = { showDeleteProjectDialog = projectWithIssues }
                )
            }
        }

        if (showAddCategoryDialog) {
            AddCategoryDialog(
                onDismiss = { showAddCategoryDialog = false },
                onConfirm = { name -> viewModel.addCategory(name) }
            )
        }

        showRenameDialog?.let { category ->
            RenameCategoryDialog(
                categoryName = category.name,
                onDismiss = { showRenameDialog = null },
                onConfirm = { newName -> viewModel.updateCategoryName(category, newName) }
            )
        }

        showDeleteDialog?.let { category ->
            DeleteCategoryDialog(
                categoryName = category.name,
                onDismiss = { showDeleteDialog = null },
                onConfirm = { viewModel.deleteCategory(category) }
            )
        }

        showDeleteProjectDialog?.let { projectWithIssues ->
            DeleteReportDialog(
                reportName = projectWithIssues.project.name,
                onDismiss = { showDeleteProjectDialog = null },
                onConfirm = { viewModel.deleteProject(projectWithIssues) }
            )
        }

        if (showCaptureSourceDialog) {
            val context = LocalContext.current
            CaptureSourceDialog(
                onDismiss = { showCaptureSourceDialog = false },
                onARCoreClick = {
                    Toast.makeText(context, "No implementado todavía", Toast.LENGTH_SHORT).show()
                },
                onManualClick = {
                    showLocalLoader = true
                    viewModel.prepareForCapture()
                    onNavigateToWebPreview(-1L)
                }
            )
        }

        if (showLocalLoader) {
            AppLoader(text = "Cargando editor...")
        }
    }
}
