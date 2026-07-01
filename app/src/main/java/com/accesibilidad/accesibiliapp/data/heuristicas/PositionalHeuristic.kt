package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.IssueCategory
import com.accesibilidad.accesibiliapp.data.entity.Scene
import com.accesibilidad.accesibiliapp.data.entity.SpatialElement
import android.util.Log
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PositionalRule(
    val targetCatalogId: String,
    val attribute: String, // "Pos_Height"
    val comparison: String, // "Between", "LessThan", "GreaterThan"
    val referenceValuesCm: List<Double>,
    val messageTemplate: String,
    val description: String = "",
    val fixSuggestions: List<String> = emptyList(),
    val score: Float = 5.0f,
    val category: IssueCategory = IssueCategory.OBJECT_POSITION,
    val dependencies: List<String> = emptyList(),
    val maxDistanceCm: Double = 100.0
)

@Serializable
@SerialName("posicion")
data class PositionalHeuristic(
    override val id: String,
    override val name: String,
    val rules: List<PositionalRule> = emptyList()
) : RASSARHeuristic() {

    override fun calcular(scene: Scene): List<AccessibilityIssue> {
        Log.d("PositionalHeuristic", "Evaluando heurística: $name (ID: $id). Reglas: ${rules.size}")
        val issues = mutableListOf<AccessibilityIssue>()
        val allElements = scene.allElements

        rules.forEach { rule ->
            // Filtramos por el catalogId del objeto
            val allTargets = allElements.filter { it.catalogId.lowercase() == rule.targetCatalogId.lowercase() }
            val targets = filterActiveTargets(allTargets, scene, rule.dependencies, rule.maxDistanceCm)
            Log.d("PositionalHeuristic", "  - Regla para '${rule.targetCatalogId}': ${targets.size} objetos activos a evaluar (de ${allTargets.size} encontrados)")
            
            targets.forEach { target ->
                // Calculamos la altura de la base desde el suelo (Z)
                val currentValueCm = target.heightFromFloor()
                val isOk = isWithinBounds(currentValueCm, rule)
                
                Log.d("PositionalHeuristic", "    * Objeto ${target.id}: Elevación calculada = %.2f cm. ¿Es válido? $isOk".format(currentValueCm))

                if (!isOk) {
                    issues.add(createIssue(target, rule, currentValueCm))
                }
            }
        }

        return issues
    }

    private fun isWithinBounds(value: Double, rule: PositionalRule): Boolean {
        if (rule.referenceValuesCm.isEmpty()) return true
        
        return when (rule.comparison.lowercase()) {
            "between" -> {
                val min = rule.referenceValuesCm[0]
                val max = if (rule.referenceValuesCm.size >= 2) rule.referenceValuesCm[1] else min
                val inBounds = value in min..max
                Log.d("PositionalHeuristic", "      > Comprobando: %.2f en rango [%.2f, %.2f] -> $inBounds".format(value, min, max))
                inBounds
            }
            "lessthan" -> {
                val limit = rule.referenceValuesCm[0]
                val inBounds = value <= limit
                Log.d("PositionalHeuristic", "      > Comprobando: %.2f <= %.2f -> $inBounds".format(value, limit))
                inBounds
            }
            "greaterthan" -> {
                val limit = rule.referenceValuesCm[0]
                val inBounds = value >= limit
                Log.d("PositionalHeuristic", "      > Comprobando: %.2f >= %.2f -> $inBounds".format(value, limit))
                inBounds
            }
            else -> true
        }
    }

    private fun createIssue(
        target: SpatialElement,
        rule: PositionalRule,
        actualValueCm: Double
    ): AccessibilityIssue {
        val actualValueInches = actualValueCm / 2.54
        Log.d("PositionalHeuristic", "      ! Creando ISSUE: %.2f cm -> %.2f inches".format(actualValueCm, actualValueInches))
        
        // Determinar el adjetivo dinámico para el mensaje
        val firstRef = rule.referenceValuesCm.firstOrNull() ?: 0.0
        val adjective = if (actualValueCm < firstRef) "low" else "high"
        
        val message = rule.messageTemplate
            .replace("XXX", adjective)
            .replace("NUM", "%.1f".format(actualValueInches))

        return AccessibilityIssue(
            category = rule.category,
            sourceObjectId = target.id,
            violationLabel = "INVALID_POSITION",
            requirementType = rule.attribute,
            messageTemplate = message,
            shortDescription = "Incorrect ${rule.attribute}: ${target.catalogId}",
            longDescription = rule.description,
            fixSuggestions = rule.fixSuggestions,
            referenceValuesInches = rule.referenceValuesCm.map { it / 2.54 },
            referenceValuesCm = rule.referenceValuesCm,
            score = rule.score
        )
    }
}