package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.graph.GraphIssue
import com.accesibilidad.accesibiliapp.data.entity.graph.ProjectGraph
import android.util.Log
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
        Log.d("ExistenceHeuristic", "Evaluando '$name' (ID: $id). Buscando targets: $targets")


        val issues = mutableListOf<GraphIssue>()
        val nodes = graph.nodes.values
        Log.d("ExistenceHeuristic", "Nodos totales en el grafo: ${graph.nodes.size}, Nodos: $nodes")

        // Buscamos nodos cuyo tipo coincida con nuestros targets
        val detectedNodes = graph.nodes.values.filter { it.type in targets }
        
        Log.d("ExistenceHeuristic", "Nodos detectados (${detectedNodes.size}): ${detectedNodes.map { "${it.type}(${it.id})" }}")

        if (detectedNodes.isNotEmpty()) {
            // Si existen, creamos un hallazgo que agrupa los IDs de los nodos encontrados
            issues.add(
                GraphIssue(
                    ruleId = id,
                    type = "existencia",
                    desc = desc,
                    score = scorePresent,
                    nodeBarriers = detectedNodes.map { it.id }
                )
            )
        } else {
            // Si no hay ninguno, nada
        }

        return issues
    }
}