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

    private val _projectId = MutableStateFlow<Long?>(null)
    
    // Conjunto de IDs de (issueId, nodeId) descartadas por el usuario
    private val _dismissedPairs = MutableStateFlow<Set<Pair<String, String>>>(emptySet())

    // Flujo reactivo del proyecto actual
    private val _currentProject = _projectId.flatMapLatest { id ->
        if (id == null || id == -1L) flowOf(null)
        else projectRepository.getProjectById(id)
    }.onEach { project ->
        _uiState.value = Web3DPreviewUiState.Success(project)
    }

    // Mapa reactivo que calcula issues cada vez que el proyecto cambia
    val objectIssuesMap: StateFlow<Map<String, List<GraphIssue>>> = _currentProject
        .combine(captureRepository.currentProjectJson) { dbProject, memoryJson ->
            // Prioridad: 1. DB Project, 2. Memory JSON
            val contentJson = dbProject?.contentJson ?: memoryJson
            contentJson
        }
        .combine(heuristicRepository.getAll()) { contentJson, heuristics ->
            if (contentJson.isNullOrEmpty() || contentJson == "{}") return@combine emptyList<GraphIssue>()
            try {
                val graph = ProjectGraph.fromJson(contentJson)
                heuristics.flatMap { it.calcular(graph) }
            } catch (e: Exception) {
                android.util.Log.e("Web3DPreviewVM", "Error calculando heurísticas", e)
                emptyList()
            }
        }
        .combine(_dismissedPairs) { allIssues, dismissedPairs ->
            val issuesByNode = mutableMapOf<String, MutableList<GraphIssue>>()
            allIssues.forEach { issue ->
                issue.nodeBarriers.forEach { nodeId ->
                    if (!dismissedPairs.contains(issue.id to nodeId)) {
                        issuesByNode.getOrPut(nodeId) { mutableListOf() }.add(issue)
                    }
                }
            }
            issuesByNode
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun loadProject(projectId: Long?) {
        _projectId.value = projectId
    }

    fun dismissIssueForNode(issueId: String, nodeId: String) {
        _dismissedPairs.update { it + (issueId to nodeId) }
    }

    fun getInitialProjectJson(): String = captureRepository.currentProjectJson.value ?: "{}"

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
