package com.accesibilidad.accesibiliapp.data.entity.graph

import kotlinx.serialization.Serializable

import java.util.UUID

/**
 * Representa un hallazgo de accesibilidad basado en el análisis del grafo.
 * Separado de la entidad 'Issue' de Room para evitar contaminación.
 */
@Serializable
data class GraphIssue(
    val id: String = UUID.randomUUID().toString(), // ID único para tracking/dismissal
    val ruleId: String = "", // Identificador de la regla heurística
    val type: String,
    val desc: String,           // Descripción general de la normativa
    val warning: String = "",    // Por qué es un problema (mensaje de alerta)
    val fix: String = "",        // Sugerencia de mejora
    val score: Float,
    val nodeBarriers: List<String> = emptyList() // IDs de los nodos involucrados
)
