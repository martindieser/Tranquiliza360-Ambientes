package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.graph.GraphIssue
import com.accesibilidad.accesibiliapp.data.entity.graph.ProjectGraph
import kotlinx.serialization.Polymorphic
import kotlinx.serialization.Serializable

@Polymorphic
@Serializable
sealed interface Heuristic {
    val id: String
    val name: String
    val desc: String
    val targets: List<String>

    fun calcular(graph: ProjectGraph): List<GraphIssue>
}
