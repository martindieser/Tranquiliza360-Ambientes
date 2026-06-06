package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.IssueCategory
import com.accesibilidad.accesibiliapp.data.entity.ContextProject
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

    override fun calcular(context: ContextProject): List<AccessibilityIssue> {
        Log.d("ExistenceHeuristic", "Evaluando '$name' (ID: $id). Buscando targets: $targets")
        Log.d("ExistenceHeuristic", context.surfaces.toString())
        Log.d("ExistenceHeuristic", context.objects.toString())

        val issues = mutableListOf<AccessibilityIssue>()

        // Buscamos objetos cuyos tipos coincidan con los targets
        val detectedObjects = targets.flatMap { target ->
            context.findObjectsByType(target)
        }

        // Buscamos superficies cuyos tipos coincidan con los targets
        val detectedSurfaces = targets.flatMap { target ->
            context.findSurfacesByType(target)
        }

        Log.d("ExistenceHeuristic", "Objetos detectados (${detectedObjects.size}), Superficies detectadas (${detectedSurfaces.size})")

        detectedObjects.forEach { obj ->
            issues.add(createIssue(obj.id))
        }

        detectedSurfaces.forEach { surface ->
            issues.add(createIssue(surface.id))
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