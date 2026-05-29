package com.accesibilidad.accesibiliapp.vistas.reports

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.accesibilidad.accesibiliapp.data.entity.CategoryEntity
import com.accesibilidad.accesibiliapp.vistas.common.EmptyState

@Composable
fun ProjectListScreen(
    navController: NavController,
    viewModel: ProjectListViewModel = hiltViewModel()
) {
    val categories by viewModel.categoriesToShow.collectAsState()
    val reports by viewModel.reportsToShow.collectAsState()
    val currentCategory by viewModel.currentCategory.collectAsState()
    val canNavigateBack by viewModel.canNavigateBack.collectAsState()

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf<CategoryEntity?>(null) }
    var showDeleteDialog by remember { mutableStateOf<CategoryEntity?>(null) }

    Scaffold(
        topBar = {
            ReportListTopBar(
                title = currentCategory?.name ?: "Accesibilidad",
                canNavigateBack = canNavigateBack,
                onBackClick = { viewModel.navigateBack() },
                onSettingsClick = { navController.navigate("heuristicMenu") },
                onCameraClick = {
                    viewModel.prepareForCapture()
                    navController.navigate("webPreviewRecording")
                }
            )
        }
    ) { paddingValues ->
        if (categories.isEmpty() && reports.isEmpty()) {
            EmptyState(
                message = "No hay nada aquí todavía.\nCrea una categoría o empieza una captura.",
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 8.dp)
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

                // Botón Añadir Categoría (Estilo Legacy)
                item("add_category_item") {
                    AddCategoryItem(onClick = { showAddCategoryDialog = true })
                }

                // Reportes Unificados
                items(reports, key = { "rep_${it.report.id}" }) { reportWithDetails ->
                    UnifiedReportItem(
                        reportWithDetails = reportWithDetails,
                        onClick = {
                            navController.navigate("web3DPreview?unifiedReportId=${reportWithDetails.report.id}")
                        },
                        onDelete = { viewModel.deleteReport(reportWithDetails) }
                    )
                }
            }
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
}
