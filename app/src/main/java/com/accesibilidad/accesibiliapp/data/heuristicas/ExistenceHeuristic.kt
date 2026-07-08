package com.accesibilidad.accesibiliapp.data.heuristicas

import android.annotation.SuppressLint
import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.IssueCategory
import com.accesibilidad.accesibiliapp.data.entity.Scene

import android.util.Log
import com.accesibilidad.accesibiliapp.data.entity.CatalogId
import com.accesibilidad.accesibiliapp.data.entity.SpatialElement
import com.accesibilidad.accesibiliapp.data.entity.Specification
import com.accesibilidad.accesibiliapp.data.entity.WithinRadius
import com.accesibilidad.accesibiliapp.data.entity.and
import com.accesibilidad.accesibiliapp.data.entity.not
import com.accesibilidad.accesibiliapp.data.entity.or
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
    // en todos los casos, hay que
    // buscar target
    // sacar dependientes si aplica
    // una vez se llega aca se evalua,
    // -> si no deben existir y hay instancias del target (cerca de sus dependencias si aplica),
    //    se crea un issue por cada instancia encontrada
    // -> si deben existir y tienen dependencias, el protagonista es la dependencia:
    //    se itera cada instancia de la dependencia y se crea un issue por cada una
    //    que no tenga el target cerca (no un único issue global)
    // -> si deben existir sin dependencias, se evalua a nivel escena: si no hay
    //    ninguna instancia del target, se crea un solo issue "scene"
    // en todos los otros casos se ignora

    private fun createDependencySpec(
        anchor: SpatialElement,
        maxDistance: Double,
        dependencies: List<String>
    ): Specification<SpatialElement> {
        val radiusSpec = WithinRadius(anchor, maxDistance)
        val catalogSpecs: List<Specification<SpatialElement>> = dependencies.map { CatalogId(it) }
        val anyCatalogSpec = catalogSpecs.reduce { acc, spec -> acc or spec }
        return radiusSpec and anyCatalogSpec
    }

    override fun calcular(scene: Scene): List<AccessibilityIssue> {
        Log.d("ExistenceHeuristic", "Evaluando heurística compuesta '$name' (ID: $id). Reglas: ${rules.size}")

        val issues = mutableListOf<AccessibilityIssue>()

        rules.forEach { rule ->
            val maxDistance = (rule.maxDistanceCm ?: 100.0f).toDouble()
            Log.i("ExistenceHeuristic", "Evaluando regla de existencia: Target = '${rule.targetId}', mustExist = ${rule.mustExist}, dependentOnIds = ${rule.dependentOnIds}, maxDistanceCm = ${rule.maxDistanceCm}")

            when {
                // el objeto NO debería existir (o no debería existir cerca de algo peligroso)
                // Protagonista: el propio target. Se reporta cada instancia encontrada.
                !rule.mustExist -> {
                    val anchors = scene.query(CatalogId(rule.targetId))

                    val validAnchors = if (rule.dependentOnIds.isNotEmpty()) {
                        anchors.filter { anchor ->
                            val depSpec = createDependencySpec(anchor, maxDistance, rule.dependentOnIds)
                            val matchedDeps = scene.query(depSpec)
                            Log.i(
                                "ExistenceHeuristic",
                                "DEPENDENCIA EXISTENCIA (No debiera existir): Objeto '${anchor.id}' (${anchor.catalogId}) " +
                                "requiere verificar cercanía (<=$maxDistance cm) con dependencias: ${rule.dependentOnIds}. " +
                                "Encontradas: ${matchedDeps.joinToString { "${it.id} (${it.catalogId})" }}"
                            )
                            matchedDeps.isNotEmpty()
                        }
                    } else {
                        anchors
                    }

                    validAnchors.forEach { anchor ->
                        issues.add(createIssue(anchor.id, rule, isMissing = false))
                    }
                }

                // el objeto DEBE existir, y depende de otra cosa (ej: GrabBar depende de Toilet)
                // Protagonista: cada instancia de la dependencia. Se reporta la que no está cubierta.
                rule.mustExist && rule.dependentOnIds.isNotEmpty() -> {
                    val dependencyAnchors = rule.dependentOnIds.flatMap { depId ->
                        scene.query(CatalogId(depId))
                    }

                    dependencyAnchors.forEach { depAnchor ->
                        val targetSpec = createDependencySpec(depAnchor, maxDistance, listOf(rule.targetId))
                        val matchedTargets = scene.query(targetSpec)
                        Log.i(
                            "ExistenceHeuristic",
                            "DEPENDENCIA EXISTENCIA (Debiera existir): Objeto base '${depAnchor.id}' (${depAnchor.catalogId}) " +
                            "requiere cercanía (<=$maxDistance cm) de '${rule.targetId}'. " +
                            "Encontrados: ${matchedTargets.joinToString { "${it.id} (${it.catalogId})" }}"
                        )
                        if (matchedTargets.isEmpty()) {
                            issues.add(createIssue(depAnchor.id, rule, isMissing = true))
                        }
                    }
                }

                // el objeto DEBE existir, sin dependencias (ej: FireAlarms)
                // Protagonista: la escena completa (no hay instancia a la que atribuir el issue)
                else -> {
                    val anchors = scene.query(CatalogId(rule.targetId))
                    if (anchors.isEmpty()) {
                        issues.add(createIssue("scene", rule, isMissing = true))
                    }
                }
            }
        }

        return issues
    }

    @SuppressLint("NewApi")
    private fun createIssue(
        sourceId: String, 
        rule: ExistenceRule, 
        isMissing: Boolean,
        customShortDesc: String? = null
    ): AccessibilityIssue {
        val defaultShortDesc = if (isMissing) "Missing item: ${rule.targetId}" else "Forbidden item: ${rule.targetId}"
        val issueShortDesc = customShortDesc ?: defaultShortDesc

        Log.i(
            "ExistenceHeuristic",
            "ISSUE CREADA por heurística '$name' ($id): " +
            "Regla para '${rule.targetId}' (mustExist: ${rule.mustExist}, dependentOn: ${rule.dependentOnIds}). Source ID: $sourceId. Estado: ${if (isMissing) "FALTANTE" else "PRESENTE (PROHIBIDO)"}. Descripción: $issueShortDesc"
        )

        return AccessibilityIssue(
            category = category,
            sourceObjectId = sourceId,
            violationLabel = if (isMissing) "MISSING" else "PRESENT",
            requirementType = "Existence",
            messageTemplate = rule.messageTemplate,
            shortDescription = issueShortDesc,
            longDescription = rule.description,
            fixSuggestions = rule.fixSuggestions,
            referenceValuesCm = emptyList(),
            score = rule.score
        )
    }
}
