package com.accesibilidad.accesibiliapp.data.repository

import android.content.res.AssetManager
import android.util.Log
import com.accesibilidad.accesibiliapp.data.entity.IssueCategory
import com.accesibilidad.accesibiliapp.data.heuristicas.ExistenceHeuristic
import com.accesibilidad.accesibiliapp.data.heuristicas.ExistenceRule
import com.accesibilidad.accesibiliapp.data.heuristicas.Heuristic
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class RubricDimension(
    val Comparison: String?,
    val Value: List<Double>?
)

@Serializable
data class RubricSource(
    val name: String,
    val url: String
)

@Serializable
data class RubricDetail(
    val Community: List<String> = emptyList(),
    val Dependency: List<String>? = null,
    val Dimension: RubricDimension? = null,
    val RelativePosition: RubricDimension? = null,
    val Existence: Boolean? = null,
    val Note: String? = null,
    val Message: String = "",
    val ADA_description: String = "",
    val Suggestions: List<String> = emptyList(),
    val Sources: List<RubricSource> = emptyList()
)

@Singleton
class RubricsLoader @Inject constructor(
    private val assetManager: AssetManager,
    private val catalogRepository: CatalogRepository
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun loadHeuristics(): List<Heuristic> {
        return try {
            val root = loadJsonData()
            val catalogMap = catalogRepository.items.associateBy { it.id.lowercase() }

            val finalHeuristics = mutableListOf<Heuristic>()
            
            finalHeuristics.addAll(buildExistenceHeuristics(root, catalogMap))

            finalHeuristics
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun loadJsonData(): Map<String, Map<String, RubricDetail>> {
        val jsonString = assetManager.open("rubrics/Rubrics_mini.json").bufferedReader().use { it.readText() }
        return json.decodeFromString(jsonString)
    }

    private fun buildExistenceHeuristics(
        root: Map<String, Map<String, RubricDetail>>,
        catalogMap: Map<String, CatalogItem>
    ): List<Heuristic> {
        val existenceRules = mutableListOf<ExistenceRule>()

        root.forEach { (jsonKey, rubrics) ->
            val jsonKeyLower = jsonKey.lowercase()
            val baseId = jsonKeyLower.split("_").first()
            
            // Buscamos si la clave completa existe, si no, intentamos con la primera parte (ej. "grabbar_existence_toilet" -> "grabbar")
            val catalogItem = catalogMap[jsonKeyLower] ?: catalogMap[baseId]
            
            if (catalogItem != null) {
                val existenceRubric = rubrics["ExistenceOrNot"]
                
                if (existenceRubric != null) {
                    val rawDependencies = existenceRubric.Dependency ?: emptyList()
                    val validDependencies = rawDependencies
                        .map { it.lowercase() }
                        .filter { catalogMap.containsKey(it) }

                    // Si el JSON pedía dependencias pero ninguna existe en nuestro catálogo -> IGNORAR
                    if (rawDependencies.isNotEmpty() && validDependencies.isEmpty()) {
                        Log.w("RubricsLoader", "Skipping rubric for '$jsonKey': no valid dependencies found in catalog.")
                        return@forEach
                    }

                    // Extraer distancia ADA en pulgadas (RelativePosition) y pasarla a CM.
                    // Si no hay valor pero hay dependencias, usamos 100.0f cm como red de seguridad.
                    val parsedDistanceCm = existenceRubric.RelativePosition?.Value?.firstOrNull()?.toFloat()?.let { it * 2.54f }
                    val finalDistanceCm = if (validDependencies.isNotEmpty()) (parsedDistanceCm ?: 100.0f) else null

                    existenceRules.add(
                        ExistenceRule(
                            targetId = catalogItem.yoloLabel,
                            mustExist = existenceRubric.Existence ?: false,
                            score = 5.0f,
                            messageTemplate = existenceRubric.Message,
                            fixSuggestions = existenceRubric.Suggestions,
                            description = existenceRubric.ADA_description,
                            dependentOnIds = validDependencies.mapNotNull { catalogMap[it]?.yoloLabel },
                            maxDistanceCm = finalDistanceCm
                        )
                    )
                }
            } else {
                Log.w("RubricsLoader", "Skipping rubric for '$jsonKey': not found in catalog.")
            }
        }

        if (existenceRules.isNotEmpty()) {
            return listOf(
                ExistenceHeuristic(
                    id = "heuristic_existence_global",
                    name = "Reglas de Existencia Críticas",
                    rules = existenceRules
                )
            )
        }
        
        return emptyList()
    }
}
