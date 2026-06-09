package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.IssueCategory
import com.accesibilidad.accesibiliapp.data.entity.Scene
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

    override fun calcular(scene: Scene): List<AccessibilityIssue> {
        Log.d("ExistenceHeuristic", "Evaluando '$name' (ID: $id). Buscando targets: $targets")

        val issues = mutableListOf<AccessibilityIssue>()

        // Buscamos elementos cuyos catalogId coincidan con los targets
        val detectedElements = scene.allElements.filter { it.catalogId in targets }

        Log.d("ExistenceHeuristic", "Elementos detectados (${detectedElements.size})")

        detectedElements.forEach { element ->
            issues.add(createIssue(element.id))
        }

        return issues
    }

    private fun createIssue(elementId: String): AccessibilityIssue {
        return AccessibilityIssue(
            category = IssueCategory.RISKY_ITEM,
            sourceObjectId = elementId,
            violationLabel = "PRESENT",
            requirementType = "Existence",
            messageTemplate = "Item '$name' detected",
            shortDescription = "Risky item: $name",
            longDescription = desc,
            fixSuggestions = listOf("Evaluate if this item is necessary or if it obstructs accessibility."),
            affectedCommunities = listOf("People with reduced mobility"),
            referenceValuesInches = emptyList(),
            referenceValuesCm = emptyList(),
            score = scorePresent
        )
    }
}