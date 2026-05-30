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
import com.accesibilidad.accesibiliapp.vistas.common.AppCard
import com.accesibilidad.accesibiliapp.vistas.common.AppDialogScaffold
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.ButtonVariant
import com.accesibilidad.accesibiliapp.vistas.common.CardVariant
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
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
                title = { AppText("Curar Objetos Detectados") },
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
            AppCard(
                variant = CardVariant.Elevated,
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
                    AppText("CONTINUAR AL WEBVIEW")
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
                AppText(
                    text = "No se detectaron objetos.\nUsa el botón + para añadir manualmente\no pulsa continuar para ver todo.",
                    textAlign = TextAlign.Center,
                    variant = TextVariant.BodyLarge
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
                    AppText(
                        text = "Elimina los objetos que no correspondan al recorrido o añade los faltantes:",
                        variant = TextVariant.BodyMedium,
                        color = AppTheme.colors.material.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = AppTheme.spacing.small)
                    )
                }
                
                items(items, key = { it.yoloLabel }) { item ->
                    AppCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = AppTheme.colors.material.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(AppTheme.spacing.medium),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                AppText(
                                    text = item.displayName,
                                    variant = TextVariant.TitleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                AppText(
                                    text = "Tag: ${item.yoloLabel}",
                                    variant = TextVariant.BodySmall,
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
        AppDialogScaffold(
            onDismiss = { showAddDialog = false },
            title = "Añadir Objeto",
            content = {
                val availableItems = viewModel.fullCatalogItems.filter { catalogItem ->
                    items.none { it.yoloLabel == catalogItem.yoloLabel }
                }
                
                if (availableItems.isEmpty()) {
                    AppText("Todos los objetos ya están en la lista.")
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
                                    AppText(
                                        text = catalogItem.displayName,
                                        variant = TextVariant.BodyLarge
                                    )
                                    AppText(
                                        text = catalogItem.yoloLabel,
                                        variant = TextVariant.BodySmall,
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
                    AppText("Cerrar")
                }
            }
        )
    }
}
