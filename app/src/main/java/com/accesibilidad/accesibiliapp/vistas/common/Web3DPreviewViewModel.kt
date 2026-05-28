package com.accesibilidad.accesibiliapp.vistas.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity
import com.accesibilidad.accesibiliapp.data.entity.graph.GraphIssue
import com.accesibilidad.accesibiliapp.data.entity.graph.ProjectGraph
import com.accesibilidad.accesibiliapp.data.model.BridgeConfig
import com.accesibilidad.accesibiliapp.data.model.CatalogManager
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import com.accesibilidad.accesibiliapp.data.repository.HeuristicRepository
import com.accesibilidad.accesibiliapp.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

@HiltViewModel
class Web3DPreviewViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val catalogManager: CatalogManager,
    private val heuristicRepository: HeuristicRepository,
    private val captureRepository: CaptureRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<Web3DPreviewUiState>(Web3DPreviewUiState.Loading)
    val uiState: StateFlow<Web3DPreviewUiState> = _uiState.asStateFlow()

    // Lista persistente de todas las issues calculadas al inicio (con sus UUIDs originales)
    private val _allCalculatedIssues = MutableStateFlow<List<GraphIssue>>(emptyList())
    
    // Conjunto de IDs de (issueId, nodeId) descartadas por el usuario
    private val _dismissedPairs = MutableStateFlow<Set<Pair<String, String>>>(emptySet())

    // Mapa reactivo que filtra las issues calculadas una sola vez contra las descartadas por nodo
    val objectIssuesMap: StateFlow<Map<String, List<GraphIssue>>> = _allCalculatedIssues
        .combine(_dismissedPairs) { allIssues, dismissedPairs ->
            val issuesByNode = mutableMapOf<String, MutableList<GraphIssue>>()
            allIssues.forEach { issue ->
                issue.nodeBarriers.forEach { nodeId ->
                    // Solo incluimos si el par (issue, nodo) no fue descartado
                    if (!dismissedPairs.contains(issue.id to nodeId)) {
                        issuesByNode.getOrPut(nodeId) { mutableListOf() }.add(issue)
                    }
                }
            }
            issuesByNode
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun loadProject(projectId: Long?) {
        viewModelScope.launch {
            try {
                if (projectId == null || projectId == -1L) {
                    _uiState.value = Web3DPreviewUiState.Success(null)
                } else {
                    // Cargamos el proyecto (una sola vez para la sesión de esta pantalla)
                    val project = projectRepository.getProjectById(projectId).first()
                    _uiState.value = Web3DPreviewUiState.Success(project)
                    
                    if (project != null) {
                        // Calculamos las heurísticas UNA SOLA VEZ aquí
                        val heuristics = heuristicRepository.getAll().first()
                        val graph = ProjectGraph.fromJson(project.contentJson)
                        val issues = heuristics.flatMap { it.calcular(graph) }
                        
                        _allCalculatedIssues.value = issues
                        android.util.Log.d("Web3DPreviewVM", "Cálculo único completado: ${issues.size} issues encontradas")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("Web3DPreviewVM", "Error en carga inicial", e)
                _uiState.value = Web3DPreviewUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun dismissIssueForNode(issueId: String, nodeId: String) {
        _dismissedPairs.update { it + (issueId to nodeId) }
    }

    fun getInitialProjectJson(): String = "{}"

    fun getBridgeConfigJson(): String {
        val recordedLabels = captureRepository.recordedLabels.value
        val config = BridgeConfig(
            viewMode = "3d",
            readOnly = true,
            integrationMode = true,
            catalog = catalogManager.getBridgeCatalog(recordedLabels)
        )
        return Json.encodeToString(config)
    }
}

sealed class Web3DPreviewUiState {
    object Loading : Web3DPreviewUiState()
    data class Success(val project: ProjectEntity?) : Web3DPreviewUiState()
    data class Error(val message: String) : Web3DPreviewUiState()
}
