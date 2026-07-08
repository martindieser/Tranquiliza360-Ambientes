package com.accesibilidad.accesibiliapp.vistas.preview

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity
import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.IssueStatus
import com.accesibilidad.accesibiliapp.data.entity.ProjectData
import com.accesibilidad.accesibiliapp.data.entity.ProjectMapper
import com.accesibilidad.accesibiliapp.data.heuristicas.Heuristic
import com.accesibilidad.accesibiliapp.data.repository.BridgeConfig
import com.accesibilidad.accesibiliapp.data.repository.CatalogRepository
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import com.accesibilidad.accesibiliapp.data.repository.HeuristicRepository
import com.accesibilidad.accesibiliapp.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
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
    private val _forceReadOnly = MutableStateFlow(false)

    // Flujo reactivo del proyecto y sus issues cargadas desde DB
    private val projectWithIssuesFlow = _projectId.flatMapLatest { pid ->
        if (pid == null || pid == -1L) {
            flowOf(null)
        } else {
            projectRepository.getProjectWithIssuesById(pid)
        }
    }

    // El reporte se considera "guardado" si el proyecto ya tiene issues en la base de datos o si se fuerza por flag.
    val isSavedReport: StateFlow<Boolean> = projectWithIssuesFlow
        .map { it != null && it.issues.isNotEmpty() }
        .combine(_forceReadOnly) { hasIssues, forced -> hasIssues || forced }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _navigationEvent = MutableSharedFlow<Unit>()
    val navigationEvent = _navigationEvent.asSharedFlow()
    
    // Conjunto de IDs de issues descartadas por el usuario (temporal en memoria)
    private val _dismissedIssueIds = MutableStateFlow<Set<String>>(emptySet())

    val currentProjectJson = _projectId.flatMapLatest { pid ->
        if (pid == null || pid == -1L) {
            captureRepository.currentProjectJson
        } else {
            projectRepository.getProjectById(pid).map { it?.toProjectDataJson() }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        // Inicializar rúbricas si es necesario
        viewModelScope.launch {
            heuristicRepository.initializeDefaultRubricsIfNeeded()
        }

        // Aseguramos que el estado pase a Success cuando el JSON esté disponible,
        // sin depender de cuándo se suscribe la UI al flujo.
        viewModelScope.launch {
            currentProjectJson.collect { json ->
                if (!json.isNullOrEmpty() && json != "{}") {
                    _uiState.value = Web3DPreviewUiState.Success(null)
                }
            }
        }
    }

    // 1. Evaluación estable: Calculamos o cargamos las issues SIN aplicar descartes de memoria todavía.
    @OptIn(ExperimentalCoroutinesApi::class)
    private val evaluatedIssuesFlow: StateFlow<List<AccessibilityIssue>> = _projectId.flatMapLatest { pid ->
        if (pid == null || pid == -1L) {
            // MODO CAPTURA: Siempre evaluamos sobre el JSON actual
            combine(captureRepository.currentProjectJson, heuristicRepository.getAll()) { json, heuristics ->
                if (json.isNullOrEmpty() || json == "{}") return@combine emptyList<AccessibilityIssue>()
                Log.d("Web3DPreviewVM", "Modo captura: Realizando evaluación inicial")
                performEvaluation(json, heuristics)
            }
        } else {
            // MODO PROYECTO GUARDADO: Priorizamos lo que hay en DB
            combine(projectRepository.getProjectWithIssuesById(pid), heuristicRepository.getAll()) { projectWithIssues, heuristics ->
                if (projectWithIssues != null && projectWithIssues.issues.isNotEmpty()) {
                    Log.d("Web3DPreviewVM", "Modo proyecto: Usando ${projectWithIssues.issues.size} issues persistidas para proyecto $pid")
                    projectWithIssues.issues
                } else {
                    val json = projectWithIssues?.project?.toProjectDataJson()
                    if (json.isNullOrEmpty()) return@combine emptyList<AccessibilityIssue>()
                    Log.d("Web3DPreviewVM", "Modo proyecto: No hay issues persistidas, evaluando")
                    performEvaluation(json, heuristics)
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun performEvaluation(json: String, heuristics: List<Heuristic>): List<AccessibilityIssue> {
        return try {
            Log.d("Web3DPreviewVM", "performEvaluation: Evaluando proyecto con JSON = $json")
            val projectData = Json { ignoreUnknownKeys = true }.decodeFromString<ProjectData>(json)
            val catalogMap = catalogRepository.items.associateBy { it.id }
            val scene = ProjectMapper.toScene(projectData, catalogMap)
            heuristics.flatMap { it.calcular(scene) }
        } catch (e: Exception) {
            Log.e("Web3DPreviewVM", "Error en evaluación de heurísticas", e)
            emptyList()
        }
    }

    // 2. Aplicación de estados: Combinamos la evaluación estable con los descartes del usuario.
    private val allIssuesWithStatusFlow: StateFlow<List<AccessibilityIssue>> = combine(
        evaluatedIssuesFlow,
        _dismissedIssueIds
    ) { allIssues, dismissedIds ->
        allIssues.map { issue ->
            if (dismissedIds.contains(issue.identifier.toString())) {
                issue.copy(status = IssueStatus.CANCELLED)
            } else {
                issue
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 3. Mapa para la UI: Filtramos solo las issues ACTIVAS asociadas a objetos reales para mostrar en el visor 3D y el sheet.
    val objectIssuesMap: StateFlow<Map<String, List<AccessibilityIssue>>> = allIssuesWithStatusFlow
        .map { list ->
            val issuesByNode = mutableMapOf<String, MutableList<AccessibilityIssue>>()
            list.forEach { issue ->
                val nodeId = issue.sourceObjectId
                if (nodeId != null && nodeId != "scene" && nodeId.trim().isNotEmpty() && issue.status == IssueStatus.ACTIVE) {
                    issuesByNode.getOrPut(nodeId) { mutableListOf() }.add(issue)
                }
            }
            issuesByNode
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // 4. Score total de todas las issues activas sumadas
    val activeIssuesScoreSum: StateFlow<Float> = allIssuesWithStatusFlow
        .map { list ->
            list.filter { it.status == IssueStatus.ACTIVE }
                .sumOf { it.score.toDouble() }
                .toFloat()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    // 5. Lista de issues globales (sin objeto asociado o asociadas a "scene")
    val globalIssues: StateFlow<List<AccessibilityIssue>> = allIssuesWithStatusFlow
        .map { list ->
            list.filter { issue ->
                val id = issue.sourceObjectId
                issue.status == IssueStatus.ACTIVE && (id == null || id == "scene" || id.trim().isEmpty())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loadProject(projectId: Long?, forceReadOnly: Boolean = false) {
        _projectId.value = projectId
        _forceReadOnly.value = forceReadOnly
    }

    fun dismissIssueForNode(issueId: String, nodeId: String) {
        _dismissedIssueIds.update { it + issueId }
    }

    fun saveReport(reportName: String) {
        viewModelScope.launch {
            val projectId = _projectId.value
            if (projectId == null || projectId == -1L) {
                // Si el proyecto no existe en DB, primero lo guardamos
                val contentJson = currentProjectJson.value ?: "{}"
                val categoryId = captureRepository.categoryId.value
                val newId = projectRepository.saveProjectFromJson(contentJson, categoryId, reportName)
                if (newId != null) {
                    saveIssuesToProject(newId)
                }
            } else {
                // Si ya existe, actualizamos su nombre y guardamos los issues
                projectRepository.updateProjectName(projectId, reportName)
                saveIssuesToProject(projectId)
            }

            captureRepository.clear()
            _navigationEvent.emit(Unit)
        }
    }

    private suspend fun saveIssuesToProject(projectId: Long) {
        // Guardamos todas las issues con su estado final (incluyendo CANCELLED)
        val issuesToSave = allIssuesWithStatusFlow.value.distinctBy { it.identifier }
        projectRepository.saveEvaluationResults(projectId, issuesToSave)
    }

    fun getInitialProjectJson(): String = currentProjectJson.value ?: "{}"

    fun getBridgeConfigJson(): String {
        val recordedLabels = captureRepository.recordedLabels.value
        val config = BridgeConfig(
            viewMode = "3d",
            readOnly = isSavedReport.value, 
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
