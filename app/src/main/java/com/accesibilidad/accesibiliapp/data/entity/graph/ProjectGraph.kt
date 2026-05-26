package com.accesibilidad.accesibiliapp.data.entity.graph

import kotlinx.serialization.Serializable

@Serializable
data class ProjectGraph(
    val nodes: Map<String, Node> = emptyMap(),
    val edges: List<Edge> = emptyList()
) {
    companion object {
        private val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

        fun fromJson(contentJson: String): ProjectGraph {
            return try {
                json.decodeFromString(contentJson)
            } catch (e: Exception) {
                // Si el JSON no tiene la estructura de grafo esperada, devolver uno vacío
                ProjectGraph()
            }
        }
    }
}

@Serializable
data class Node(
    val id: String,
    val type: String, // ej: "puerta", "pared", "inodoro", "espacio_libre"
    val name: String = "",
    val properties: Map<String, String> = emptyMap()
)

@Serializable
data class Edge(
    val nodeAId: String,
    val nodeBId: String,
    val distanceCm: Float,
    val isNavigable: Boolean = true,
    val properties: Map<String, String> = emptyMap()
)
