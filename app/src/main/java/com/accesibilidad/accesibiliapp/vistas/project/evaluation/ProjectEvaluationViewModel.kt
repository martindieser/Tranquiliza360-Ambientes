package com.accesibilidad.accesibiliapp.vistas.project.evaluation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.entity.Barrier
import com.accesibilidad.accesibiliapp.data.entity.Issue
import com.accesibilidad.accesibiliapp.data.entity.ReportEntity
import com.accesibilidad.accesibiliapp.data.entity.ReportMetadata
import com.accesibilidad.accesibiliapp.data.entity.graph.GraphIssue
import com.accesibilidad.accesibiliapp.data.entity.graph.ProjectGraph
import com.accesibilidad.accesibiliapp.data.repository.HeuristicRepository
import com.accesibilidad.accesibiliapp.data.repository.ProjectRepository
import com.accesibilidad.accesibiliapp.data.repository.ReportRepository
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
    private val heuristicsRepository: HeuristicRepository,
    private val reportRepository: ReportRepository
) : ViewModel() {
// ... rest of class

    private val _projectId = MutableStateFlow<Long?>(null)
    
    val evaluationResults: StateFlow<Map<String, List<GraphIssue>>> = _projectId
        .filterNotNull()
        .flatMapLatest { id -> projectRepository.getProjectById(id) }
        .filterNotNull()
        .combine(heuristicsRepository.getAll()) { project, heuristics ->
            val graph = ProjectGraph.fromJson(project.contentJson)
            heuristics.associate { heuristic ->
                heuristic.name to heuristic.calcular(graph)
            }.filterValues { it.isNotEmpty() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun setProjectId(id: Long) {
        _projectId.value = id
    }

    suspend fun generateReport(reportName: String, activeIssues: List<GraphIssue>): Long? {
        val projectId = _projectId.value ?: return null
        
        return withContext(Dispatchers.IO) {
            try {
                val metadata = ReportMetadata(
                    name = reportName,
                    image = ByteArray(0), // No hay imagen en evaluación de grafo por ahora
                    categoryId = null // O podrías obtener la del proyecto
                )

                val issuesWithBarriers = activeIssues.map { graphIssue ->
                    val issue = Issue(
                        type = graphIssue.type,
                        desc = graphIssue.desc,
                        score = graphIssue.score
                    )
                    // Como pediste no contaminar Barrier, aquí creamos barreras "dummy" o vacías 
                    // si el sistema de reportes actual las exige, o simplemente no las incluimos.
                    // Para que sea compatible con el sistema de reportes, creamos una lista vacía.
                    com.accesibilidad.accesibiliapp.data.entity.IssueWithBarriers(issue, emptyList())
                }

                val reportEntity = ReportEntity(
                    metadata = metadata,
                    issues = issuesWithBarriers
                )

                reportRepository.insertReport(reportEntity)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
}
