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
            val catalogIds = getValidCatalogIds()

            val finalHeuristics = mutableListOf<Heuristic>()
            
            // Fase 1 y 2: Recolección e Instanciación de Heurísticas de Existencia
            finalHeuristics.addAll(buildExistenceHeuristics(root, catalogIds))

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

    private fun getValidCatalogIds(): Set<String> {
        return catalogRepository.items.map { it.id.lowercase() }.toSet()
    }

    private fun buildExistenceHeuristics(
        root: Map<String, Map<String, RubricDetail>>,
        catalogIds: Set<String>
    ): List<Heuristic> {
        val existenceRules = mutableListOf<ExistenceRule>()

        root.forEach { (itemName, rubrics) ->
            val targetId = itemName.lowercase()
            
            if (targetId in catalogIds) {
                val existenceRubric = rubrics["ExistenceOrNot"]
                
                if (existenceRubric != null && (existenceRubric.Dependency == null || existenceRubric.Dependency.isEmpty())) {
                    existenceRules.add(
                        ExistenceRule(
                            targetId = targetId,
                            mustExist = existenceRubric.Existence ?: false,
                            score = 5.0f,
                            messageTemplate = existenceRubric.Message,
                            fixSuggestions = existenceRubric.Suggestions,
                            description = existenceRubric.ADA_description
                        )
                    )
                }
            } else {
                Log.w("RubricsLoader", "Skipping rubric for '$itemName': not found in catalog.")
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
