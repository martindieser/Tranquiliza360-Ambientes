package com.accesibilidad.accesibiliapp.vistas.preview

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.accesibilidad.accesibiliapp.data.entity.graph.GraphIssue
import com.accesibilidad.accesibiliapp.vistas.common.AppButton
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphEvaluationScreen(
    onNavigateToReport: (Long) -> Unit,
    projectId: Long,
    viewModel: ProjectEvaluationViewModel = hiltViewModel()
) {
    val results by viewModel.evaluationResults.collectAsState()
    var dismissedIssues by remember { mutableStateOf(setOf<GraphIssue>()) }
    var showNameDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(projectId) {
        viewModel.setProjectId(projectId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resultados") },
                actions = {
                    AppButton(onClick = { showNameDialog = true }) {
                        Text("Generar Reporte")
                    }
                }
            )
        }
    ) { padding ->
        // ... (rest of LazyColumn)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(AppTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)
        ) {
            results.forEach { (heuristicName, issues) ->
                item {
                    Text(
                        text = heuristicName,
                        style = AppTheme.typography.material.titleMedium,
                        modifier = Modifier.padding(vertical = AppTheme.spacing.small)
                    )
                }
                
                items(issues) { issue ->
                    val isDismissed = dismissedIssues.contains(issue)
                    
                    StyledCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {}
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(AppTheme.spacing.medium)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = issue.desc, style = AppTheme.typography.material.bodyLarge)
                                Text(
                                    text = "Score: ${issue.score}",
                                    style = AppTheme.typography.material.bodySmall,
                                    color = AppTheme.colors.material.secondary
                                )
                            }
                            
                            IconButton(onClick = {
                                dismissedIssues = if (isDismissed) {
                                    dismissedIssues - issue
                                } else {
                                    dismissedIssues + issue
                                }
                            }) {
                                Icon(
                                    imageVector = if (isDismissed) Icons.Default.Check else Icons.Default.Delete,
                                    contentDescription = if (isDismissed) "Restaurar" else "Descartar",
                                    tint = if (isDismissed) AppTheme.colors.material.primary else AppTheme.colors.material.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNameDialog) {
        ReportNameDialog(
            onDismiss = { showNameDialog = false },
            onConfirm = { name ->
                scope.launch {
                    val allFlattened = results.values.flatten()
                    val activeOnes = allFlattened.filter { !dismissedIssues.contains(it) }
                    val reportId = viewModel.generateReport(name, activeOnes)
                    if (reportId != null) {
                        showNameDialog = false
                        onNavigateToReport(reportId)
                    }
                }
            }
        )
    }
}
