package com.accesibilidad.accesibiliapp.data.repository

import android.content.res.AssetManager
import android.util.Log
import com.accesibilidad.accesibiliapp.data.entity.IssueCategory
import com.accesibilidad.accesibiliapp.data.heuristicas.*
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

    // Mapeo exclusivo para elementos estructurales que no están en el catálogo
    private val structuralMappings = mapOf(
        "door" to "door",
        "opening" to "door",
        "window" to "window",
        "wall" to "wall"
    )

    fun loadHeuristics(): List<Heuristic> {
        return try {
            val root = loadJsonData()
            val catalogMap = catalogRepository.items.associateBy { it.id.lowercase() }

            val finalHeuristics = mutableListOf<Heuristic>()
            
            finalHeuristics.addAll(buildExistenceHeuristics(root, catalogMap))
            finalHeuristics.addAll(buildDimHeightHeuristics(root, catalogMap))
            finalHeuristics.addAll(buildPositionalHeuristics(root, catalogMap))
            finalHeuristics.addAll(buildRadiusHeuristics(root, catalogMap))

            finalHeuristics
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Resuelve el ID técnico de un objeto. 
     * Solo mapea a estructurales (door, window, wall) si no está en el catálogo.
     */
    private fun resolveCatalogId(jsonKey: String, catalogMap: Map<String, CatalogItem>): String? {
        val keyLower = jsonKey.lowercase()
        val baseId = keyLower.split("_").first()

        // 1. Prioridad: Buscar en el catálogo de muebles
        val catalogId = (catalogMap[keyLower] ?: catalogMap[baseId])?.id
        if (catalogId != null) return catalogId

        // 2. Si no es mueble, ver si es un elemento estructural permitido
        return structuralMappings[keyLower] ?: structuralMappings[baseId]
    }

    private fun buildRadiusHeuristics(
        root: Map<String, Map<String, RubricDetail>>,
        catalogMap: Map<String, CatalogItem>
    ): List<Heuristic> {
        val rules = mutableListOf<RadiusRule>()
        Log.d("RubricsLoader", "Building Radius heuristics from ${root.size} items")

        root.forEach { (jsonKey, rubrics) ->
            val resolvedId = resolveCatalogId(jsonKey, catalogMap)

            if (resolvedId != null) {
                rubrics["Radius"]?.let { detail ->
                    val dimension = detail.Dimension
                    if (dimension != null && dimension.Value != null) {
                        val radiusInches = dimension.Value.firstOrNull() ?: 0.0
                        val radiusCm = radiusInches * 2.54
                        Log.d("RubricsLoader", "Found Radius for $resolvedId: $radiusInches inches -> $radiusCm cm")
                        
                        rules.add(
                            RadiusRule(
                                targetCatalogId = resolvedId,
                                radiusCm = radiusCm,
                                messageTemplate = detail.Message,
                                description = detail.ADA_description,
                                fixSuggestions = detail.Suggestions
                            )
                        )
                    }
                }
            }
        }

        Log.d("RubricsLoader", "Total Radius rules created: ${rules.size}")
        if (rules.isNotEmpty()) {
            return listOf(
                RadiusHeuristic(
                    id = "heuristic_radius_global",
                    name = "Reglas de Espacio Libre (Radio)",
                    rules = rules
                )
            )
        }
        return emptyList()
    }

    private fun buildPositionalHeuristics(
        root: Map<String, Map<String, RubricDetail>>,
        catalogMap: Map<String, CatalogItem>
    ): List<Heuristic> {
        val rules = mutableListOf<PositionalRule>()
        Log.d("RubricsLoader", "Building Positional heuristics from ${root.size} items")

        root.forEach { (jsonKey, rubrics) ->
            val resolvedId = resolveCatalogId(jsonKey, catalogMap)

            if (resolvedId != null) {
                rubrics["Pos_Height"]?.let { detail ->
                    val dimension = detail.Dimension
                    if (dimension != null && dimension.Value != null) {
                        val refValuesCm = dimension.Value.map { it * 2.54 }
                        Log.d("RubricsLoader", "Found Pos_Height for $resolvedId: ${dimension.Value} inches -> $refValuesCm cm")
                        
                        val rawDependencies = detail.Dependency ?: emptyList()
                        val validDependencies = rawDependencies
                            .map { it.lowercase() }
                            .filter { catalogMap.containsKey(it) || structuralMappings.containsKey(it) }

                        val resolvedDependencies = validDependencies.mapNotNull { depKey ->
                            (catalogMap[depKey] ?: catalogMap[depKey.split("_").first()])?.id 
                                ?: structuralMappings[depKey] 
                                ?: depKey
                        }

                        val parsedDistanceCm = detail.RelativePosition?.Value?.firstOrNull()?.let { it * 2.54 }
                        val maxDistanceCm = parsedDistanceCm ?: 100.0

                        rules.add(
                            PositionalRule(
                                targetCatalogId = resolvedId,
                                attribute = "Pos_Height",
                                comparison = dimension.Comparison ?: "Between",
                                referenceValuesCm = refValuesCm,
                                messageTemplate = detail.Message,
                                description = detail.ADA_description,
                                fixSuggestions = detail.Suggestions,
                                dependencies = resolvedDependencies,
                                maxDistanceCm = maxDistanceCm
                            )
                        )
                    }
                }
            }
        }

        Log.d("RubricsLoader", "Total Positional rules created: ${rules.size}")
        if (rules.isNotEmpty()) {
            return listOf(
                PositionalHeuristic(
                    id = "heuristic_positional_global",
                    name = "Reglas de Posición (Elevación)",
                    rules = rules
                )
            )
        }
        return emptyList()
    }

    private fun buildDimHeightHeuristics(
        root: Map<String, Map<String, RubricDetail>>,
        catalogMap: Map<String, CatalogItem>
    ): List<Heuristic> {
        val rules = mutableListOf<DimensionRule>()
        Log.d("RubricsLoader", "Building DimHeight heuristics from ${root.size} items")

        root.forEach { (jsonKey, rubrics) ->
            val resolvedId = resolveCatalogId(jsonKey, catalogMap)

            if (resolvedId != null) {
                rubrics["Dim_Height"]?.let { detail ->
                    val dimension = detail.Dimension
                    if (dimension != null && dimension.Value != null) {
                        val refValuesCm = dimension.Value.map { it * 2.54 }
                        Log.d("RubricsLoader", "Found Dim_Height for $resolvedId: ${dimension.Value} inches -> $refValuesCm cm")
                        
                        val rawDependencies = detail.Dependency ?: emptyList()
                        val validDependencies = rawDependencies
                            .map { it.lowercase() }
                            .filter { catalogMap.containsKey(it) || structuralMappings.containsKey(it) }

                        val resolvedDependencies = validDependencies.mapNotNull { depKey ->
                            (catalogMap[depKey] ?: catalogMap[depKey.split("_").first()])?.id 
                                ?: structuralMappings[depKey] 
                                ?: depKey
                        }

                        val parsedDistanceCm = detail.RelativePosition?.Value?.firstOrNull()?.let { it * 2.54 }
                        val maxDistanceCm = parsedDistanceCm ?: 100.0

                        rules.add(
                            DimensionRule(
                                targetCatalogId = resolvedId,
                                attribute = "Dim_Height",
                                comparison = dimension.Comparison ?: "Between",
                                referenceValuesCm = refValuesCm,
                                messageTemplate = detail.Message,
                                description = detail.ADA_description,
                                fixSuggestions = detail.Suggestions,
                                dependencies = resolvedDependencies,
                                maxDistanceCm = maxDistanceCm
                            )
                        )
                    }
                }
            }
        }

        Log.d("RubricsLoader", "Total DimHeight rules created: ${rules.size}")
        if (rules.isNotEmpty()) {
            return listOf(
                DimensionHeuristic(
                    id = "heuristic_dim_height_global",
                    name = "Reglas de Altura de Superficie",
                    rules = rules
                )
            )
        }
        return emptyList()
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
            val resolvedId = resolveCatalogId(jsonKey, catalogMap)
            
            if (resolvedId != null) {
                val existenceRubric = rubrics["ExistenceOrNot"]
                
                if (existenceRubric != null) {
                    val rawDependencies = existenceRubric.Dependency ?: emptyList()
                    val validDependencies = rawDependencies
                        .map { it.lowercase() }
                        .filter { catalogMap.containsKey(it) || structuralMappings.containsKey(it) }

                    if (rawDependencies.isNotEmpty() && validDependencies.isEmpty()) {
                        Log.w("RubricsLoader", "Skipping rubric for '$jsonKey': no valid dependencies found.")
                        return@forEach
                    }

                    val parsedDistanceCm = existenceRubric.RelativePosition?.Value?.firstOrNull()?.toFloat()?.let { it * 2.54f }
                    val finalDistanceCm = if (validDependencies.isNotEmpty()) (parsedDistanceCm ?: 100.0f) else null

                    existenceRules.add(
                        ExistenceRule(
                            targetId = resolvedId,
                            mustExist = existenceRubric.Existence ?: false,
                            score = 5.0f,
                            messageTemplate = existenceRubric.Message,
                            fixSuggestions = existenceRubric.Suggestions,
                            description = existenceRubric.ADA_description,
                            dependentOnIds = validDependencies.mapNotNull { depKey ->
                                (catalogMap[depKey] ?: catalogMap[depKey.split("_").first()])?.yoloLabel 
                                    ?: structuralMappings[depKey] 
                                    ?: depKey
                            },
                            maxDistanceCm = finalDistanceCm
                        )
                    )
                }
            } else {
                Log.w("RubricsLoader", "Skipping rubric for '$jsonKey': not found in catalog or structural mappings.")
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