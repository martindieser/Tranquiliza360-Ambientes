package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.IssueCategory
import com.accesibilidad.accesibiliapp.data.entity.Scene
import com.accesibilidad.accesibiliapp.data.entity.SpatialElement
import android.util.Log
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
        val allElements = scene.allElements
        Log.d("RadiusHeuristic", "  - Total elementos en escena para chequear: ${allElements.size}")

        rules.forEach { rule ->
            // Filtramos por el catalogId del objeto que requiere espacio libre
            val targets = allElements.filter { it.catalogId.lowercase() == rule.targetCatalogId.lowercase() }
            Log.d("RadiusHeuristic", "  - Regla para '${rule.targetCatalogId}': ${targets.size} objetos objetivo encontrados")
            
            targets.forEach { target ->
                // Buscamos elementos dentro del radio especificado
                val targetPos = target.position()
                Log.d("RadiusHeuristic", "    > Analizando entorno de ${target.id} (${target.catalogId})")
                Log.d("RadiusHeuristic", "      - Posición Objetivo: (x=%.2f, y=%.2f, z=%.2f)".format(targetPos.x, targetPos.y, targetPos.z))
                Log.d("RadiusHeuristic", "      - Radio requerido: ${rule.radiusCm} cm")
                
                // Log de depuración para ver todas las posiciones y distancias
                allElements.filter { it.id != target.id }.forEach { other ->
                    val otherPos = other.position()
                    val dist = com.accesibilidad.accesibiliapp.data.entity.DistanceCalculator.distanceBetween(target, other)
                    Log.v("RadiusHeuristic", "      . Elemento: ${other.id} (${other.catalogId}) en (x=%.2f, y=%.2f, z=%.2f) -> Distancia: %.2f cm".format(
                        otherPos.x, otherPos.y, otherPos.z, dist
                    ))
                }

                val obstacles = scene.elementsWithinRadius(target, rule.radiusCm)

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

    private fun createIssue(
        target: SpatialElement,
        rule: RadiusRule,
        obstacles: List<SpatialElement>
    ): AccessibilityIssue {
        val obstacleNames = obstacles.joinToString(", ") { it.catalogId }
        val radiusInches = rule.radiusCm / 2.54
        
        val message = rule.messageTemplate
            .replace("OBSTACLES", obstacleNames)
            .replace("NUM", "%.1f".format(radiusInches))

        return AccessibilityIssue(
            category = rule.category,
            sourceObjectId = target.id,
            violationLabel = "OBSTRUCTION_DETECTED",
            requirementType = "Radius",
            messageTemplate = message,
            shortDescription = "Obstruction near ${target.catalogId}",
            longDescription = rule.description,
            fixSuggestions = rule.fixSuggestions,
            referenceValuesInches = listOf(radiusInches),
            referenceValuesCm = listOf(rule.radiusCm),
            score = rule.score
        )
    }
}
