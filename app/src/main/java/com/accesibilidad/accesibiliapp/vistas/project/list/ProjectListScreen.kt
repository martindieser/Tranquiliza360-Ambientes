package com.accesibilidad.accesibiliapp.vistas.project.list

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.accesibilidad.accesibiliapp.data.entity.CategoryEntity
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity
import com.accesibilidad.accesibiliapp.vistas.common.refactor.StyledListItem
import com.accesibilidad.accesibiliapp.vistas.report.list.components.*

@Composable
fun ProjectListScreen(
    navController: NavController,
    viewModel: ProjectListViewModel = hiltViewModel()
) {
    val categories by viewModel.categoriesToShow.collectAsState()
    val projects by viewModel.projectsToShow.collectAsState()
    val currentCategory by viewModel.currentCategory.collectAsState()
    val canNavigateBack by viewModel.canNavigateBack.collectAsState()

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf<CategoryEntity?>(null) }
    var showDeleteDialog by remember { mutableStateOf<CategoryEntity?>(null) }
    var showImageSourceDialog by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.prepareForCaptureWithImage(it)
            navController.navigate("cameraDetection")
        }
    }

    Scaffold(
        topBar = {
            ReportListTopBar(
                title = currentCategory?.name ?: "",
                canNavigateBack = canNavigateBack,
                onBackClick = { viewModel.navigateBack() },
                onSettingsClick = { navController.navigate("heuristicMenu") },
                onCameraClick = { showImageSourceDialog = true }
            )
        }
    ) { paddingValues ->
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

            // Proyectos
            items(projects, key = { "proj_${it.id}" }) { project ->
                StyledListItem(
                    onClick = { 
                        navController.navigate("webPreviewRecording?projectId=${project.id}") 
                    }
                ) {
                    Column {
                        Text(text = project.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "ID Externo: ${project.externalId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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

    if (showImageSourceDialog) {
        ImageSourceDialog(
            onDismiss = { showImageSourceDialog = false },
            onCameraClick = {
                showImageSourceDialog = false
                viewModel.prepareForCapture()
                navController.navigate("cameraDetection")
            },
            onGalleryClick = {
                showImageSourceDialog = false
                imagePickerLauncher.launch("image/*")
            },
            onWebPreviewClick = {
                showImageSourceDialog = false
                navController.navigate("webPreviewRecording")
            }
        )
    }
}
