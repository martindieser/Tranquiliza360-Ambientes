package com.accesibilidad.accesibiliapp.data.heuristicas

import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.IssueCategory
import com.accesibilidad.accesibiliapp.data.entity.Scene
import com.accesibilidad.accesibiliapp.data.entity.SpatialElement
import com.accesibilidad.accesibiliapp.data.entity.CatalogId
import com.accesibilidad.accesibiliapp.data.entity.WithinRadius
import com.accesibilidad.accesibiliapp.data.entity.Specification
import com.accesibilidad.accesibiliapp.data.entity.and
import com.accesibilidad.accesibiliapp.data.entity.or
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
    // La heuristica por cada regla busca las instancias del objeto especificado en el target
    // Por cada instancia se busca los elementos dependientes que esten "cerca" (si aplica)
    // El "cerca" es determinado por el cálculo de distancia entre los centroides de
    // cada objeto con el valor máximo especificado en la rúbrica (RelativePosition)
    // Finalmente, se calcula la altura desde el piso para el objeto target este en el rango esperado, si no lo esta se crea la issue.
    // Este último paso simplifica el cálculo al tomar como referencia el suelo, ya que en muchos casos en ADA se especifica superficies
    // especficas del objeto. Por ejemplo, el punto mas profundo de la bañera, etc.
    override fun calcular(scene: Scene): List<AccessibilityIssue> {
        Log.d("PositionalHeuristic", "Evaluando heurística: $name (ID: $id). Reglas: ${rules.size}")
        val issues = mutableListOf<AccessibilityIssue>()
        rules.forEach { rule ->
            val anchors = scene.query(CatalogId(rule.targetCatalogId))
            Log.i("PositionalHeuristic", "Evaluando regla posicional: Target = '${rule.targetCatalogId}', attribute = '${rule.attribute}', dependencies = ${rule.dependencies},comparison = '${rule.comparison}', referenceValuesCm = ${rule.referenceValuesCm}")
            
            // Filtrar las anclas que son válidas según sus dependencias (si aplica)
            val validAnchors = if (rule.dependencies.isNotEmpty()) {
                anchors.filter { anchor ->
                    val depSpec = createDependencySpec(anchor, rule.maxDistanceCm, rule.dependencies)
                    val matchedDeps = scene.query(depSpec)
                    Log.i(
                        "PositionalHeuristic",
                        "DEPENDENCIA POSICIONAL: Objeto '${anchor.id}' (${anchor.catalogId}) " +
                        "requiere verificar cercanía (<=${rule.maxDistanceCm} cm) con dependencias: ${rule.dependencies}. " +
                        "Encontradas: ${matchedDeps.joinToString { "${it.id} (${it.catalogId})" }}"
                    )
                    matchedDeps.isNotEmpty()
                }
            } else {
                anchors
            }
            Log.i("PositionalHeuristic", "Anchors encontrados: ${validAnchors.size}")

            // Para cada ancla válida se calcula la altura y crea la issue si es necesario
            validAnchors.forEach { anchor ->
                val currentValueCm = anchor.heightFromFloor()
                val isOk = isWithinBounds(currentValueCm, rule.comparison, rule.referenceValuesCm, "PositionalHeuristic")
                
                Log.d("PositionalHeuristic", "    * Objeto ${anchor.id}: Altura calculada = %.2f cm. ¿Es válido? $isOk".format(currentValueCm))

                if (!isOk) {
                    issues.add(createIssue(anchor, rule, currentValueCm))
                }
            }
        }

        return issues
    }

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

    private fun createIssue(
        target: SpatialElement,
        rule: PositionalRule,
        actualValueCm: Double
    ): AccessibilityIssue {

        Log.d("PositionalHeuristic", "      ! Creando ISSUE: %.2f cm ".format(actualValueCm))
        
        // Determinar el adjetivo dinámico para el mensaje
        val firstRef = rule.referenceValuesCm.firstOrNull() ?: 0.0
        val adjective = if (actualValueCm < firstRef) "low" else "high"
        
        val message = rule.messageTemplate
            .replace("XXX", adjective)
            .replace("NUM", "%.1f".format(actualValueCm))

        Log.i(
            "PositionalHeuristic",
            "ISSUE CREADA por heurística '$name' ($id) en objeto '${target.id}' (${target.catalogId}): " +
            "Atributo '${rule.attribute}' falló comprobación de posición. Valor actual: %.2f cm, esperado/referencia: ${rule.referenceValuesCm} cm (Comparación: ${rule.comparison}). Mensaje: $message"
                .format(actualValueCm)
        )

        return AccessibilityIssue(
            category = rule.category,
            sourceObjectId = target.id,
            violationLabel = "INVALID_POSITION",
            requirementType = rule.attribute,
            messageTemplate = message,
            shortDescription = "Incorrect ${rule.attribute}: ${target.catalogId}",
            longDescription = rule.description,
            fixSuggestions = rule.fixSuggestions,
            referenceValuesCm = rule.referenceValuesCm,
            score = rule.score
        )
    }
}
