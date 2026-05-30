package com.accesibilidad.accesibiliapp.vistas.settings

import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.accesibilidad.accesibiliapp.data.heuristicas.Heuristic
import com.accesibilidad.accesibiliapp.vistas.common.ListScreenScaffold
import com.accesibilidad.accesibiliapp.vistas.settings.components.*

@Composable
fun HeuristicListScreen(
    navController: NavController,
    viewModel: HeuristicListViewModel = hiltViewModel()
) {
    // 1. Recolección de Estado
    val heuristics by viewModel.getAll.collectAsState(initial = emptyList())
    val labels by viewModel.labels.collectAsState(initial = emptyList())

    // 2. Estados Locales (Gestión de Diálogos)
    var showAddEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<Heuristic?>(null) }
    var heuristicToEdit by remember { mutableStateOf<Heuristic?>(null) }

    ListScreenScaffold(
        title = "Heurísticas",
        isEmpty = heuristics.isEmpty(),
        onBack = { navController.popBackStack() },
        actions = {
            IconButton(onClick = {
                heuristicToEdit = null // Modo Crear
                showAddEditDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir heurística")
            }
        }
    ) {
        items(heuristics) { heuristic ->
            HeuristicItem(
                heuristic = heuristic,
                onClick = {
                    heuristicToEdit = heuristic // Modo Editar
                    showAddEditDialog = true
                },
                onDelete = { showDeleteDialog = heuristic }
            )
        }
    }

    // 4. Gestión de Diálogos (Externalizados)

    if (showAddEditDialog) {
        AddEditHeuristicDialog(
            heuristicToEdit = heuristicToEdit,
            labels = labels,
            labelToIdMap = viewModel.labelToIdMap,
            onDismiss = { showAddEditDialog = false },
            onSave = { heuristic ->
                viewModel.add(heuristic) // El repositorio maneja si es update o insert por el ID
            }
        )
    }

    showDeleteDialog?.let { heuristic ->
        DeleteHeuristicDialog(
            heuristicName = heuristic.name,
            onDismiss = { showDeleteDialog = null },
            onConfirm = {
                viewModel.delete(heuristic.id)
            }
        )
    }
}
