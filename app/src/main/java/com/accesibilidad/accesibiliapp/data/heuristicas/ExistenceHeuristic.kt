package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.IssueCategory
import com.accesibilidad.accesibiliapp.data.entity.Scene
import android.util.Log
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExistenceRule(
    val targetId: String,
    val mustExist: Boolean,
    val score: Float,
    val messageTemplate: String,
    val fixSuggestions: List<String> = emptyList(),
    val description: String = ""
)

@Serializable
@SerialName("existencia")
data class ExistenceHeuristic(
    override val id: String,
    override val name: String,
    val rules: List<ExistenceRule> = emptyList(),
    val category: IssueCategory = IssueCategory.RISKY_ITEM
) : Heuristic {

    override fun calcular(scene: Scene): List<AccessibilityIssue> {
        Log.d("ExistenceHeuristic", "Evaluando heurística compuesta '$name' (ID: $id). Reglas: ${rules.size}")

        val issues = mutableListOf<AccessibilityIssue>()
        val detectedElements = scene.allElements

        rules.forEach { rule ->
            val targetIdLower = rule.targetId.lowercase()
            val matches = detectedElements.filter { it.catalogId.lowercase() == targetIdLower }

            if (rule.mustExist) {
                // Caso: El objeto DEBE existir
                if (matches.isEmpty()) {
                    Log.d("ExistenceHeuristic", "REGLA FALLIDA: Falta objeto obligatorio '${rule.targetId}'")
                    issues.add(createIssue("scene", rule, isMissing = true))
                }
            } else {
                // Caso: El objeto NO DEBE existir
                matches.forEach { element ->
                    Log.d("ExistenceHeuristic", "REGLA FALLIDA: Objeto prohibido detectado '${rule.targetId}' (ID: ${element.id})")
                    issues.add(createIssue(element.id, rule, isMissing = false))
                }
            }
        }

        return issues
    }

    private fun createIssue(sourceId: String, rule: ExistenceRule, isMissing: Boolean): AccessibilityIssue {
        return AccessibilityIssue(
            category = category,
            sourceObjectId = sourceId,
            violationLabel = if (isMissing) "MISSING" else "PRESENT",
            requirementType = "Existence",
            messageTemplate = rule.messageTemplate,
            shortDescription = if (isMissing) "Missing item: ${rule.targetId}" else "Forbidden item: ${rule.targetId}",
            longDescription = rule.description,
            fixSuggestions = rule.fixSuggestions,
            referenceValuesInches = emptyList(),
            referenceValuesCm = emptyList(),
            score = rule.score
        )
    }
}
