package com.accesibilidad.accesibiliapp.vistas.reports

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.accesibilidad.accesibiliapp.data.entity.CategoryEntity
import com.accesibilidad.accesibiliapp.data.entity.newreport.UnifiedReportWithDetails
import com.accesibilidad.accesibiliapp.vistas.template.ListScreenScaffold
import com.accesibilidad.accesibiliapp.vistas.reports.components.AddCategoryDialog
import com.accesibilidad.accesibiliapp.vistas.reports.components.CategoryItem
import com.accesibilidad.accesibiliapp.vistas.reports.components.DeleteCategoryDialog
import com.accesibilidad.accesibiliapp.vistas.reports.components.DeleteReportDialog
import com.accesibilidad.accesibiliapp.vistas.reports.components.RenameCategoryDialog
import com.accesibilidad.accesibiliapp.vistas.reports.components.UnifiedReportItem

import androidx.compose.material3.MaterialTheme

@Composable
fun ProjectListScreen(
    onNavigateToCapture: () -> Unit,
    onNavigateTo3DPreview: (Long) -> Unit,
    viewModel: ProjectListViewModel = hiltViewModel()
) {
    val categories by viewModel.categoriesToShow.collectAsState()
    val reports by viewModel.reportsToShow.collectAsState()
    val currentCategory by viewModel.currentCategory.collectAsState()
    val canNavigateBack by viewModel.canNavigateBack.collectAsState()

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf<CategoryEntity?>(null) }
    var showDeleteDialog by remember { mutableStateOf<CategoryEntity?>(null) }
    var showDeleteReportDialog by remember { mutableStateOf<UnifiedReportWithDetails?>(null) }

    BackHandler(enabled = canNavigateBack) {
        viewModel.navigateBack()
    }

    ListScreenScaffold(
        title = if (canNavigateBack) currentCategory?.name ?: "Accesibilidad" else "Proyectos",
        isEmpty = categories.isEmpty() && reports.isEmpty(),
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
                viewModel.prepareForCapture()
                onNavigateToCapture()
            }) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Capturar"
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

        // Reportes Unificados
        items(reports, key = { "rep_${it.report.id}" }) { reportWithDetails ->
            UnifiedReportItem(
                reportWithDetails = reportWithDetails,
                onClick = {
                    onNavigateTo3DPreview(reportWithDetails.report.id)
                },
                onDelete = { showDeleteReportDialog = reportWithDetails }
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

    showDeleteReportDialog?.let { reportWithDetails ->
        DeleteReportDialog(
            reportName = reportWithDetails.report.name,
            onDismiss = { showDeleteReportDialog = null },
            onConfirm = { viewModel.deleteReport(reportWithDetails) }
        )
    }
}
