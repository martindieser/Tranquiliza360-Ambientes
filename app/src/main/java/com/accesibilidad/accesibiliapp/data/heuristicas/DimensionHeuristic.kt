package com.accesibilidad.accesibiliapp.data.heuristicas

import android.annotation.SuppressLint
import android.os.Build
import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.IssueCategory
import com.accesibilidad.accesibiliapp.data.entity.Scene
import com.accesibilidad.accesibiliapp.data.entity.SpatialElement
import android.util.Log
import androidx.annotation.RequiresApi
import com.accesibilidad.accesibiliapp.data.entity.CatalogId
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DimensionRule(
    val targetCatalogId: String,
    val attribute: String, // "Dim_Height"
    val comparison: String, // "Between", "LessThan", "GreaterThan"
    val referenceValuesCm: List<Double>,
    val messageTemplate: String,
    val description: String = "",
    val fixSuggestions: List<String> = emptyList(),
    val score: Float = 5.0f,
    val category: IssueCategory = IssueCategory.OBJECT_DIMENSION,
    val dependencies: List<String> = emptyList(),
    val maxDistanceCm: Double
)

@Serializable
@SerialName("dimension")
data class DimensionHeuristic(
    override val id: String,
    override val name: String,
    val rules: List<DimensionRule> = emptyList()
) : RASSARHeuristic() {
    // La heuristica por cada regla busca las instancias del objeto especificado en el target
    // Luego verifica que la altura este dentro del rango esperado
    // Si no lo es crea una issue
    override fun calcular(scene: Scene): List<AccessibilityIssue> {
        Log.d("DimensionHeuristic", "Evaluando heurística: $name (ID: $id). Reglas: ${rules.size}")
        val issues = mutableListOf<AccessibilityIssue>()

        rules.forEach { rule ->
            // Filtramos por el catalogId del objeto
            val targets = scene.query(CatalogId(rule.targetCatalogId))
            Log.d("DimensionHeuristic", "  - Regla para '${rule.targetCatalogId}': ${targets.size} objetos activos a evaluar")
            
            targets.forEach { target ->
                // Calculamos la altura total de la superficie desde el suelo (Z + altura objeto)
                val currentValueCm = target.heightFromFloor()
                val isOk = isWithinBounds(currentValueCm, rule.comparison, rule.referenceValuesCm, "DimensionHeuristic")
                
                Log.d("DimensionHeuristic", "    * Objeto ${target.id}: Altura calculada = %.2f cm. ¿Es válido? $isOk".format(currentValueCm))

                if (!isOk) {
                    issues.add(createIssue(target, rule, currentValueCm))
                }
            }
        }

        return issues
    }


    @SuppressLint("NewApi")
    private fun createIssue(
        target: SpatialElement,
        rule: DimensionRule,
        actualValueCm: Double
    ): AccessibilityIssue {
        val actualValueInches = actualValueCm / 2.54
        Log.d("DimensionHeuristic", "      ! Creando ISSUE: %.2f cm -> %.2f inches".format(actualValueCm, actualValueInches))
        
        // Determinar el adjetivo dinámico para el mensaje
        val firstRef = rule.referenceValuesCm.firstOrNull() ?: 0.0
        val adjective = if (actualValueCm < firstRef) "short" else "tall"
        
        val message = rule.messageTemplate
            .replace("XXX", adjective)
            .replace("NUM", "%.1f".format(actualValueInches))

        Log.i(
            "IssueCreated",
            "ISSUE CREADA por heurística '$name' ($id) en objeto '${target.id}' (${target.catalogId}): " +
            "Atributo '${rule.attribute}' falló comprobación. Valor actual: %.2f cm (%.2f in), esperado/referencia: ${rule.referenceValuesCm} cm (Comparación: ${rule.comparison}). Mensaje: $message"
                .format(actualValueCm, actualValueInches)
        )

        return AccessibilityIssue(
            category = rule.category,
            sourceObjectId = target.id,
            violationLabel = "INVALID_DIMENSION",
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
