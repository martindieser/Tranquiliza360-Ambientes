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
import com.accesibilidad.accesibiliapp.data.repository.UnifiedReportRepository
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
    private val captureRepository: CaptureRepository,
    private val unifiedReportRepository: UnifiedReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<Web3DPreviewUiState>(Web3DPreviewUiState.Loading)
    val uiState: StateFlow<Web3DPreviewUiState> = _uiState.asStateFlow()

    private val _projectId = MutableStateFlow<Long?>(null)
    private val _unifiedReportId = MutableStateFlow<Long?>(null)
    val isSavedReport = _unifiedReportId.map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _navigationEvent = MutableSharedFlow<Unit>()
    val navigationEvent = _navigationEvent.asSharedFlow()
    
    // Conjunto de IDs de (issueId, nodeId) descartadas por el usuario
    private val _dismissedPairs = MutableStateFlow<Set<Pair<String, String>>>(emptySet())

    // Flujo reactivo del proyecto (desde DB projects o desde UnifiedReport)
    val currentProjectJson = _projectId.flatMapLatest { pid ->
        if (pid == null || pid == -1L) {
            _unifiedReportId.flatMapLatest { rid ->
                if (pid == -1L && rid == null) {
                    // Caso: Empezando proyecto nuevo, usamos memoria
                    captureRepository.currentProjectJson
                } else if (rid != null) {
                    // Caso: Cargando reporte unificado guardado
                    unifiedReportRepository.getReportById(rid).map { it?.report?.contentJson }
                } else {
                    flowOf(null)
                }
            }
        } else {
            // Caso: Cargando proyecto de DB (legacy projects)
            projectRepository.getProjectById(pid).map { it?.contentJson }
        }
    }.onEach { json ->
        if (json != null) {
            _uiState.value = Web3DPreviewUiState.Success(null)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Mapa reactivo de issues: Si viene de UnifiedReport, usamos las guardadas. Si no, calculamos.
    val objectIssuesMap: StateFlow<Map<String, List<GraphIssue>>> = combine(
        currentProjectJson,
        _unifiedReportId,
        heuristicRepository.getAll(),
        _dismissedPairs
    ) { json, rid, heuristics, dismissedPairs ->
        if (json.isNullOrEmpty() || json == "{}") return@combine emptyMap<String, List<GraphIssue>>()
        
        val allIssues = if (rid != null) {
            // Cargar issues guardadas del reporte
            val reportWithDetails = unifiedReportRepository.getReportById(rid).first()
            reportWithDetails?.issues?.map { detail ->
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
            } ?: emptyList()
        } else {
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
        _projectId.value = projectId
        _unifiedReportId.value = unifiedReportId
    }

    fun dismissIssueForNode(issueId: String, nodeId: String) {
        _dismissedPairs.update { it + (issueId to nodeId) }
    }

    fun saveReport(reportName: String) {
        viewModelScope.launch {
            val contentJson = currentProjectJson.value ?: "{}"
            
            // Obtenemos todas las issues actuales (filtradas)
            val currentIssuesMap = objectIssuesMap.value
            val issuesToSave = currentIssuesMap.values.flatten().distinctBy { it.id }

            // Intentamos obtener categoryId del proyecto legacy o de la captura actual
            val pid = _projectId.value
            val categoryId = if (pid != null && pid != -1L) {
                projectRepository.getProjectById(pid).first()?.categoryId
            } else {
                captureRepository.categoryId.value
            }

            unifiedReportRepository.saveUnifiedReport(
                name = reportName,
                contentJson = contentJson,
                categoryId = categoryId,
                issues = issuesToSave
            )

            _navigationEvent.emit(Unit)
        }
    }

    fun getInitialProjectJson(): String = currentProjectJson.value ?: "{}"

    fun getBridgeConfigJson(): String {
        val recordedLabels = captureRepository.recordedLabels.value
        val config = BridgeConfig(
            viewMode = "3d",
            readOnly = _unifiedReportId.value != null, // Solo lectura si es un reporte guardado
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
