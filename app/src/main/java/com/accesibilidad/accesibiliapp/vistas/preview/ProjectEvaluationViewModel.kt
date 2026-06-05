package com.accesibilidad.accesibiliapp.vistas.preview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.ContextProject
import com.accesibilidad.accesibiliapp.data.repository.HeuristicRepository
import com.accesibilidad.accesibiliapp.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProjectEvaluationViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val heuristicsRepository: HeuristicRepository
) : ViewModel() {

    private val _projectId = MutableStateFlow<Long?>(null)
    
    val evaluationResults: StateFlow<Map<String, List<AccessibilityIssue>>> = _projectId
        .filterNotNull()
        .flatMapLatest { id -> projectRepository.getProjectById(id) }
        .filterNotNull()
        .combine(heuristicsRepository.getAll()) { project, heuristics ->
            val context = ContextProject.fromFloors(project.floors)
            heuristics.associate { heuristic ->
                heuristic.name to heuristic.calcular(context)
            }.filterValues { it.isNotEmpty() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun setProjectId(id: Long) {
        _projectId.value = id
    }

    suspend fun generateReport(reportName: String, activeIssues: List<AccessibilityIssue>): Long? {
        val projectId = _projectId.value ?: return null
        
        return withContext(Dispatchers.IO) {
            try {
                // Now we save results directly to the project
                projectRepository.saveEvaluationResults(projectId, activeIssues)
                projectId
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
}
