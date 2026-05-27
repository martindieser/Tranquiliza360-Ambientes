package com.accesibilidad.accesibiliapp.data.entity.graph

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
data class ProjectGraph(
    val nodes: Map<String, Node> = emptyMap(),
    val edges: List<Edge> = emptyList()
) {
    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun fromJson(contentJson: String): ProjectGraph {
            return try {
                android.util.Log.d("ProjectGraph", "Intentando decodificar JSON: $contentJson")
                val element = json.parseToJsonElement(contentJson)
                
                // Formato directo de ProjectGraph
                if (element is JsonObject && element.containsKey("nodes")) {
                    val graph = json.decodeFromJsonElement<ProjectGraph>(element)
                    android.util.Log.d("ProjectGraph", "Formato directo detectado. Nodos: ${graph.nodes.size}")
                    return graph
                }

                // Formato de Editor 2D (con floors)
                if (element is JsonObject && element.containsKey("floors")) {
                    android.util.Log.d("ProjectGraph", "Formato Editor 2D detectado. Mapeando...")
                    val nodes = mutableMapOf<String, Node>()
                    element["floors"]?.jsonArray?.forEach { floor ->
                        val floorObj = floor.jsonObject
                        
                        // Mapear furniture
                        floorObj["furniture"]?.jsonArray?.forEach { f ->
                            val obj = f.jsonObject
                            val id = obj["id"]?.jsonPrimitive?.content ?: ""
                            val type = obj["catalogId"]?.jsonPrimitive?.content ?: "unknown"
                            if (id.isNotEmpty()) nodes[id] = Node(id, type, type)
                        }
                        
                        // Mapear doors
                        floorObj["doors"]?.jsonArray?.forEach { d ->
                            val obj = d.jsonObject
                            val id = obj["id"]?.jsonPrimitive?.content ?: ""
                            if (id.isNotEmpty()) nodes[id] = Node(id, "door", "Puerta")
                        }
                    }
                    android.util.Log.d("ProjectGraph", "Mapeo completado. Nodos extraídos: ${nodes.size}")
                    return ProjectGraph(nodes)
                }

                android.util.Log.w("ProjectGraph", "Formato JSON no reconocido")
                ProjectGraph()
            } catch (e: Exception) {
                android.util.Log.e("ProjectGraph", "Error: ${e.message}")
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
