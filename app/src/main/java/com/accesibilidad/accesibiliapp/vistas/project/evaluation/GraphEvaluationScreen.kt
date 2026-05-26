package com.accesibilidad.accesibiliapp.vistas.project.evaluation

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
import androidx.navigation.NavController
import com.accesibilidad.accesibiliapp.data.entity.graph.GraphIssue
import com.accesibilidad.accesibiliapp.vistas.common.StyledCard
import com.accesibilidad.accesibiliapp.vistas.review.components.ReportNameDialog
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphEvaluationScreen(
    navController: NavController,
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
                    Button(onClick = { showNameDialog = true }) {
                        Text("Generar Reporte")
                    }
                }
            )
        }
    ) { padding ->
        // ... (LazyColumn content same as before)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            results.forEach { (heuristicName, issues) ->
                item {
                    Text(
                        text = heuristicName,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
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
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = issue.desc, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "Score: ${issue.score}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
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
                                    tint = if (isDismissed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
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
                        navController.navigate("reports/$reportId") {
                            popUpTo("projectList")
                        }
                    }
                }
            }
        )
    }
}
