package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.IssueCategory
import com.accesibilidad.accesibiliapp.data.entity.Scene
import com.accesibilidad.accesibiliapp.data.entity.DistanceCalculator
import android.util.Log
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExistenceRule(
    val targetId: String, // Catalog ID
    val mustExist: Boolean,
    val score: Float,
    val messageTemplate: String,
    val fixSuggestions: List<String> = emptyList(),
    val description: String = "",
    val dependentOnIds: List<String> = emptyList(), // Catalog IDs
    val maxDistanceCm: Float? = null
)

@Serializable
@SerialName("existencia")
data class ExistenceHeuristic(
    override val id: String,
    override val name: String,
    val rules: List<ExistenceRule> = emptyList(),
    val category: IssueCategory = IssueCategory.RISKY_ITEM
) : RASSARHeuristic() {

    override fun calcular(scene: Scene): List<AccessibilityIssue> {
        Log.d("ExistenceHeuristic", "Evaluando heurística compuesta '$name' (ID: $id). Reglas: ${rules.size}")

        val issues = mutableListOf<AccessibilityIssue>()
        val allElements = scene.allElements

        rules.forEach { rule ->
            val targets = allElements.filter { it.catalogId.lowercase() == rule.targetId.lowercase() }
            val hasDependencies = rule.dependentOnIds.isNotEmpty()

            if (!hasDependencies) {
                // --- CASO GLOBAL (Sin dependencias) ---
                if (rule.mustExist) {
                    if (targets.isEmpty()) {
                        issues.add(createIssue("scene", rule, isMissing = true))
                    }
                } else {
                    targets.forEach { issues.add(createIssue(it.id, rule, isMissing = false)) }
                }
            } else {
                // --- CASO CON DEPENDENCIAS ---
                val dependencies = allElements.filter { it.catalogId.lowercase() in rule.dependentOnIds.map { id -> id.lowercase() } }
                val maxDist = rule.maxDistanceCm?.toDouble() ?: 100.0

                if (!rule.mustExist) {
                    // "No pueden estar juntos" (Peligros)
                    targets.forEach { target ->
                        val isNearAnyDependency = dependencies.any { DistanceCalculator.distanceBetween(target, it) <= maxDist }
                        if (isNearAnyDependency) {
                            issues.add(createIssue(target.id, rule, isMissing = false))
                        }
                    }
                } else {
                    // "Tienen que existir juntos" (Seguridad)
                    // 1. Validar Targets existentes: Deben estar cerca de una dependencia
                    targets.forEach { target ->
                        val hasNearDependency = dependencies.any { DistanceCalculator.distanceBetween(target, it) <= maxDist }
                        if (!hasNearDependency) {
                            issues.add(createIssue(target.id, rule, isMissing = false, customShortDesc = "Misplaced item: ${rule.targetId}"))
                        }
                    }
                    // 2. Validar Dependencias huérfanas: Cada dependencia debe tener un target cerca
                    dependencies.forEach { dep ->
                        val hasNearTarget = targets.any { DistanceCalculator.distanceBetween(it, dep) <= maxDist }
                        if (!hasNearTarget) {
                            issues.add(createIssue(dep.id, rule, isMissing = true, customShortDesc = "Missing item: ${rule.targetId} near ${dep.catalogId}"))
                        }
                    }
                }
            }
        }

        return issues
    }

    private fun createIssue(
        sourceId: String, 
        rule: ExistenceRule, 
        isMissing: Boolean,
        customShortDesc: String? = null
    ): AccessibilityIssue {
        val defaultShortDesc = if (isMissing) "Missing item: ${rule.targetId}" else "Forbidden item: ${rule.targetId}"
        return AccessibilityIssue(
            category = category,
            sourceObjectId = sourceId,
            violationLabel = if (isMissing) "MISSING" else "PRESENT",
            requirementType = "Existence",
            messageTemplate = rule.messageTemplate,
            shortDescription = customShortDesc ?: defaultShortDesc,
            longDescription = rule.description,
            fixSuggestions = rule.fixSuggestions,
            referenceValuesInches = emptyList(),
            referenceValuesCm = emptyList(),
            score = rule.score
        )
    }
}