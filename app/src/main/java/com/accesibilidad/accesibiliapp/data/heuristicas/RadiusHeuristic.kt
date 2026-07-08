package com.accesibilidad.accesibiliapp.data.heuristicas

import android.annotation.SuppressLint
import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.IssueCategory
import com.accesibilidad.accesibiliapp.data.entity.Scene
import com.accesibilidad.accesibiliapp.data.entity.SpatialElement
import com.accesibilidad.accesibiliapp.data.entity.Room
import com.accesibilidad.accesibiliapp.data.entity.RoomContaining
import com.accesibilidad.accesibiliapp.data.entity.WithinRadius
import android.util.Log
import com.accesibilidad.accesibiliapp.data.entity.CatalogId
import com.accesibilidad.accesibiliapp.data.entity.Centroid2DDistance
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RadiusRule(
    val targetCatalogId: String,
    val radiusCm: Double,
    val messageTemplate: String,
    val description: String = "",
    val fixSuggestions: List<String> = emptyList(),
    val score: Float = 5.0f,
    val category: IssueCategory = IssueCategory.RISKY_ITEM
)

@Serializable
@SerialName("radio")
data class RadiusHeuristic(
    override val id: String,
    override val name: String,
    val rules: List<RadiusRule> = emptyList()
) : Heuristic {

    override fun calcular(scene: Scene): List<AccessibilityIssue> {
        Log.d("RadiusHeuristic", "Evaluando heurística: $name (ID: $id). Reglas: ${rules.size}")
        val issues = mutableListOf<AccessibilityIssue>()

        rules.forEach { rule ->
            val targets = scene.query(CatalogId(rule.targetCatalogId)) // Busca todas las puertas de la escena
            Log.d("RadiusHeuristic", "  - Regla para '${rule.targetCatalogId}': ${targets.size} objetos objetivo encontrados")
            
            targets.forEach { target ->
                // Buscamos elementos dentro del radio especificado dentro de la habitación que contiene la puerta
                val room = scene.query(RoomContaining(target.id)).firstOrNull()
                val obstacles = room?.query(
                    WithinRadius(target, rule.radiusCm, calculator = Centroid2DDistance())) ?: emptyList()

                if (obstacles.isNotEmpty()) {
                    Log.d("RadiusHeuristic", "    ! INFRACCIÓN: Encontrados ${obstacles.size} obstáculos: ${obstacles.joinToString { it.catalogId }}")
                    issues.add(createIssue(target, rule, obstacles))
                } else {
                    Log.d("RadiusHeuristic", "    + OK: Espacio despejado alrededor de ${target.id}")
                }
            }
        }

        return issues
    }
    @SuppressLint("NewApi")
    private fun createIssue(
        target: SpatialElement,
        rule: RadiusRule,
        obstacles: List<SpatialElement>
    ): AccessibilityIssue {
        val obstacleNames = obstacles.joinToString(", ") { it.catalogId }
        
        val message = rule.messageTemplate
            .replace("OBSTACLES", obstacleNames)
            .replace("NUM", "%.1f".format(rule.radiusCm))

        Log.i(
            "IssueCreated",
            "ISSUE CREADA por heurística '$name' ($id) en objeto '${target.id}' (${target.catalogId}): " +
            "Se detectó obstrucción dentro del radio de %.2f cm. Obstáculos: ${obstacles.joinToString { "${it.id} (${it.catalogId})" }}. Mensaje: $message"
                .format(rule.radiusCm)
        )

        return AccessibilityIssue(
            category = rule.category,
            sourceObjectId = target.id,
            violationLabel = "OBSTRUCTION_DETECTED",
            requirementType = "Radius",
            messageTemplate = message,
            shortDescription = "Obstruction near ${target.catalogId}",
            longDescription = rule.description,
            fixSuggestions = rule.fixSuggestions,
            referenceValuesCm = listOf(rule.radiusCm),
            score = rule.score
        )
    }
}
