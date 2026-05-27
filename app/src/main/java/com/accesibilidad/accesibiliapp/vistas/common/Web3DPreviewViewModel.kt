package com.accesibilidad.accesibiliapp.vistas.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity
import com.accesibilidad.accesibiliapp.data.entity.graph.GraphIssue
import com.accesibilidad.accesibiliapp.data.entity.graph.ProjectGraph
import com.accesibilidad.accesibiliapp.data.model.BridgeConfig
import com.accesibilidad.accesibiliapp.data.model.CatalogManager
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
    private val heuristicRepository: HeuristicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<Web3DPreviewUiState>(Web3DPreviewUiState.Loading)
    val uiState: StateFlow<Web3DPreviewUiState> = _uiState.asStateFlow()

    private val _projectId = MutableStateFlow<Long?>(null)

    // Mapa de nodeId -> Lista de GraphIssue (Lógica exclusiva de Preview 3D)
    val objectIssuesMap: StateFlow<Map<String, List<GraphIssue>>> = _projectId
        .flatMapLatest { id ->
            if (id == null || id == -1L) flowOf(null)
            else projectRepository.getProjectById(id)
        }
        .combine(heuristicRepository.getAll()) { project, heuristics ->
            if (project == null) return@combine emptyMap()
            
            try {
                val graph = ProjectGraph.fromJson(project.contentJson)
                val issuesByNode = mutableMapOf<String, MutableList<GraphIssue>>()
                
                heuristics.forEach { heuristic ->
                    val issues = heuristic.calcular(graph)
                    issues.forEach { issue ->
                        issue.nodeBarriers.forEach { nodeId ->
                            issuesByNode.getOrPut(nodeId) { mutableListOf() }.add(issue)
                        }
                    }
                }
                issuesByNode
            } catch (e: Exception) {
                android.util.Log.e("Web3DPreviewVM", "Error en evaluación", e)
                emptyMap()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun loadProject(projectId: Long?) {
        _projectId.value = projectId
        viewModelScope.launch {
            try {
                if (projectId == null || projectId == -1L) {
                    _uiState.value = Web3DPreviewUiState.Success(null)
                } else {
                    projectRepository.getProjectById(projectId).collect { project ->
                        _uiState.value = Web3DPreviewUiState.Success(project)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = Web3DPreviewUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun getInitialProjectJson(): String = "{}"

    fun getBridgeConfigJson(): String {
        val config = BridgeConfig(
            viewMode = "3d",
            readOnly = true,
            integrationMode = true,
            catalog = catalogManager.getBridgeCatalog()
        )
        return Json.encodeToString(config)
    }
}

sealed class Web3DPreviewUiState {
    object Loading : Web3DPreviewUiState()
    data class Success(val project: ProjectEntity?) : Web3DPreviewUiState()
    data class Error(val message: String) : Web3DPreviewUiState()
}
