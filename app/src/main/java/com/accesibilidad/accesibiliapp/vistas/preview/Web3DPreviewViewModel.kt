package com.accesibilidad.accesibiliapp.vistas.preview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity
import com.accesibilidad.accesibiliapp.data.entity.graph.GraphIssue
import com.accesibilidad.accesibiliapp.data.entity.graph.ProjectGraph
import com.accesibilidad.accesibiliapp.data.repository.BridgeConfig
import com.accesibilidad.accesibiliapp.data.repository.CatalogRepository
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import com.accesibilidad.accesibiliapp.data.repository.HeuristicRepository
import com.accesibilidad.accesibiliapp.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import javax.inject.Inject

@HiltViewModel
class Web3DPreviewViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val catalogRepository: CatalogRepository,
    private val heuristicRepository: HeuristicRepository,
    private val captureRepository: CaptureRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<Web3DPreviewUiState>(Web3DPreviewUiState.Loading)
    val uiState: StateFlow<Web3DPreviewUiState> = _uiState.asStateFlow()

    private val _projectId = MutableStateFlow<Long?>(null)
    
    // El reporte se considera "guardado" si el proyecto ya tiene issues en la base de datos.
    // Para simplificar la UI, podemos mantener este flag si hay issues cargadas.
    private val _hasSavedIssues = MutableStateFlow(false)
    val isSavedReport: StateFlow<Boolean> = _hasSavedIssues.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<Unit>()
    val navigationEvent = _navigationEvent.asSharedFlow()
    
    // Conjunto de IDs de (issueId, nodeId) descartadas por el usuario
    private val _dismissedPairs = MutableStateFlow<Set<Pair<String, String>>>(emptySet())

    // Flujo reactivo del proyecto y sus issues
    private val projectWithIssuesFlow = _projectId.flatMapLatest { pid ->
        if (pid == null || pid == -1L) {
            flowOf(null)
        } else {
            projectRepository.getProjectWithIssuesById(pid)
        }
    }

    val currentProjectJson = _projectId.flatMapLatest { pid ->
        if (pid == null || pid == -1L) {
            captureRepository.currentProjectJson
        } else {
            projectRepository.getProjectById(pid).map { it?.contentJson }
        }
    }.onEach { json ->
        if (json != null) {
            _uiState.value = Web3DPreviewUiState.Success(null)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Mapa reactivo de issues: Si ya hay issues en DB para este proyecto, las usamos. Si no, calculamos.
    val objectIssuesMap: StateFlow<Map<String, List<GraphIssue>>> = combine(
        currentProjectJson,
        projectWithIssuesFlow,
        heuristicRepository.getAll(),
        _dismissedPairs
    ) { json, projectWithIssues, heuristics, dismissedPairs ->
        if (json.isNullOrEmpty() || json == "{}") return@combine emptyMap<String, List<GraphIssue>>()
        
        val allIssues = if (projectWithIssues != null && projectWithIssues.issues.isNotEmpty()) {
            _hasSavedIssues.value = true
            projectWithIssues.issues.map { detail ->
                GraphIssue(
                    id = detail.issue.originalIssueId,
                    type = detail.issue.type,
                    desc = detail.issue.description,
                    fix = detail.issue.fixSuggestion,
                    warning = detail.issue.warningText,
                    nodeBarriers = detail.nodes.map { it.nodeId },
                    ruleId = detail.issue.ruleId,
                    score = detail.issue.score
                )
            }
        } else {
            _hasSavedIssues.value = false
            // Calcular heurísticas al vuelo
            try {
                val graph = ProjectGraph.fromJson(json)
                heuristics.flatMap { it.calcular(graph) }
            } catch (e: Exception) {
                emptyList()
            }
        }

        // Aplicar descartes
        val issuesByNode = mutableMapOf<String, MutableList<GraphIssue>>()
        allIssues.forEach { issue ->
            issue.nodeBarriers.forEach { nodeId ->
                if (!dismissedPairs.contains(issue.id to nodeId)) {
                    issuesByNode.getOrPut(nodeId) { mutableListOf() }.add(issue)
                }
            }
        }
        issuesByNode
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun loadProject(projectId: Long?, unifiedReportId: Long? = null) {
        // Ignoramos unifiedReportId ya que ahora todo es por projectId
        _projectId.value = projectId
    }

    fun dismissIssueForNode(issueId: String, nodeId: String) {
        _dismissedPairs.update { it + (issueId to nodeId) }
    }

    fun saveReport(reportName: String) {
        viewModelScope.launch {
            val projectId = _projectId.value
            if (projectId == null || projectId == -1L) {
                // Si el proyecto no existe en DB, primero lo guardamos
                val contentJson = currentProjectJson.value ?: "{}"
                val categoryId = captureRepository.categoryId.value
                val newId = projectRepository.saveProjectFromJson(contentJson, categoryId)
                if (newId != null) {
                    saveIssuesToProject(newId)
                }
            } else {
                saveIssuesToProject(projectId)
            }

            _navigationEvent.emit(Unit)
        }
    }

    private suspend fun saveIssuesToProject(projectId: Long) {
        val currentIssuesMap = objectIssuesMap.value
        val issuesToSave = currentIssuesMap.values.flatten().distinctBy { it.id }
        projectRepository.saveEvaluationResults(projectId, issuesToSave)
    }

    fun getInitialProjectJson(): String = currentProjectJson.value ?: "{}"

    fun getBridgeConfigJson(): String {
        val recordedLabels = captureRepository.recordedLabels.value
        val config = BridgeConfig(
            viewMode = "3d",
            readOnly = _hasSavedIssues.value, 
            integrationMode = true,
            catalog = catalogRepository.getBridgeCatalog(recordedLabels)
        )
        return Json.encodeToString(config)
    }
}

sealed class Web3DPreviewUiState {
    object Loading : Web3DPreviewUiState()
    data class Success(val project: ProjectEntity?) : Web3DPreviewUiState()
    data class Error(val message: String) : Web3DPreviewUiState()
}
