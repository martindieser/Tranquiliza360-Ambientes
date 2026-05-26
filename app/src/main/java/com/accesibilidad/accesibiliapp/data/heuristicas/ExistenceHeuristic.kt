package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.graph.GraphIssue
import com.accesibilidad.accesibiliapp.data.entity.graph.ProjectGraph
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("existencia")
data class ExistenceHeuristic(
    override val id: String,
    override val name: String,
    override val desc: String,
    override val targets: List<String>,
    val scorePresent: Float,
    val scoreMissing: Float
) : Heuristic {

    override fun calcular(graph: ProjectGraph): List<GraphIssue> {
        val issues = mutableListOf<GraphIssue>()

        // Buscamos nodos cuyo tipo coincida con nuestros targets
        val detectedNodes = graph.nodes.values.filter { it.type in targets }

        if (detectedNodes.isNotEmpty()) {
            // Si existen, creamos un hallazgo que agrupa los IDs de los nodos encontrados
            issues.add(
                GraphIssue(
                    type = "existencia",
                    desc = desc,
                    score = scorePresent,
                    nodeBarriers = detectedNodes.map { it.id }
                )
            )
        } else {
            // Si no hay ninguno, podríamos reportar que falta
            issues.add(
                GraphIssue(
                    type = "existencia_ausente",
                    desc = "No se encontró: $name",
                    score = scoreMissing
                )
            )
        }

        return issues
    }
}