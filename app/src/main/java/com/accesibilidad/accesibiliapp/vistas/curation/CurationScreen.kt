package com.accesibilidad.accesibiliapp.vistas.curation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.accesibilidad.accesibiliapp.vistas.common.AppButton
import com.accesibilidad.accesibiliapp.vistas.common.ButtonVariant
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurationScreen(
    onNavigateToWebPreview: (Long) -> Unit,
    projectId: Long = -1L,
    viewModel: WebPreviewCurationViewModel = hiltViewModel()
) {
    val items by viewModel.curationItems.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Curar Objetos Detectados") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = AppTheme.colors.material.surface,
                    titleContentColor = AppTheme.colors.material.onSurface
                )
            )
        },
        floatingActionButton = {

            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = AppTheme.colors.material.secondaryContainer,
                contentColor = AppTheme.colors.material.onSecondaryContainer
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir objeto manualmente")
            }
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppButton(
                    onClick = {
                        viewModel.confirmCuration()
                        onNavigateToWebPreview(projectId)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppTheme.spacing.medium)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(AppTheme.spacing.small))
                    Text("CONTINUAR AL WEBVIEW")
                }
            }
        }
    ) { paddingValues ->
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No se detectaron objetos.\nUsa el botón + para añadir manualmente\no pulsa continuar para ver todo.",
                    textAlign = TextAlign.Center,
                    style = AppTheme.typography.material.bodyLarge
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = AppTheme.spacing.medium),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.listSpacing),
                contentPadding = PaddingValues(top = AppTheme.spacing.medium, bottom = 80.dp)
            ) {
                item {
                    Text(
                        text = "Elimina los objetos que no correspondan al recorrido o añade los faltantes:",
                        style = AppTheme.typography.material.bodyMedium,
                        color = AppTheme.colors.material.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = AppTheme.spacing.small)
                    )
                }
                
                items(items, key = { it.yoloLabel }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.material.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(AppTheme.spacing.medium),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.displayName,
                                    style = AppTheme.typography.material.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tag: ${item.yoloLabel}",
                                    style = AppTheme.typography.material.bodySmall,
                                    color = AppTheme.colors.material.onSurfaceVariant
                                )
                            }
                            
                            IconButton(
                                onClick = { viewModel.removeItem(item.yoloLabel) },
                                colors = IconButtonDefaults.iconButtonColors(contentColor = AppTheme.colors.material.error)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Añadir Objeto") },
            text = {
                val availableItems = viewModel.fullCatalogItems.filter { catalogItem ->
                    items.none { it.yoloLabel == catalogItem.yoloLabel }
                }
                
                if (availableItems.isEmpty()) {
                    Text("Todos los objetos ya están en la lista.")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp)
                    ) {
                        items(availableItems) { catalogItem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.addItem(catalogItem.yoloLabel)
                                        showAddDialog = false
                                    }
                                    .padding(vertical = AppTheme.spacing.listSpacing, horizontal = AppTheme.spacing.small),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = catalogItem.displayName,
                                        style = AppTheme.typography.material.bodyLarge
                                    )
                                    Text(
                                        text = catalogItem.yoloLabel,
                                        style = AppTheme.typography.material.bodySmall,
                                        color = AppTheme.colors.material.onSurfaceVariant
                                    )
                                }
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = AppTheme.spacing.small),
                                thickness = 0.5.dp,
                                color = AppTheme.colors.material.outlineVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                AppButton(
                    variant = ButtonVariant.Text,
                    onClick = { showAddDialog = false }
                ) {
                    Text("Cerrar")
                }
            }
        )
    }
}
