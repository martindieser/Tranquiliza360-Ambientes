package com.accesibilidad.accesibiliapp.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class CatalogItem(
    val yoloId: Int,
    val id: String,
    val yoloLabel: String,
    val name: String,
    val category: String,
    val icon: String,
    val color: String,
    val width: Int,
    val depth: Int,
    val height: Int,
    val modelFile: String
)

@Serializable
data class FurnitureDef(
    val id: String,
    val name: String,
    val category: String,
    val icon: String,
    val color: String,
    val width: Int,
    val depth: Int,
    val height: Int,
    val modelUrl: String? = null
)

@Serializable
data class BridgeConfig(
    val viewMode: String = "2d",
    val readOnly: Boolean = false,
    val integrationMode: Boolean = true,
    val catalog: List<FurnitureDef> = emptyList()
)

@Singleton
class CatalogRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val assetsBaseUrl = "https://appassets.androidplatform.net/assets/models/"
    
    val items: List<CatalogItem> by lazy {
        try {
            val jsonString = context.assets.open("catalog.json").bufferedReader().use { it.readText() }
            json.decodeFromString<List<CatalogItem>>(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Devuelve la lista de labels para YOLO en el orden de sus IDs.
     */
    fun getLabelsForYolo(): List<String> {
        if (items.isEmpty()) return emptyList()
        val maxId = items.maxOf { it.yoloId }
        val labels = MutableList(maxId + 1) { "unknown" }
        items.forEach { labels[it.yoloId] = it.yoloLabel }
        return labels
    }

    /**
     * Devuelve el catálogo formateado para el WebView (Svelte).
     * Opcionalmente filtra por etiquetas detectadas.
     */
    fun getBridgeCatalog(filterLabels: Set<String> = emptySet()): List<FurnitureDef> {
        val itemsToFormat = if (filterLabels.isEmpty()) {
            items
        } else {
            items.filter { it.yoloLabel in filterLabels }
        }

        return itemsToFormat.map { item ->
            FurnitureDef(
                id = item.id,
                name = item.name,
                category = item.category,
                icon = item.icon,
                color = item.color,
                width = item.width,
                depth = item.depth,
                height = item.height,
                modelUrl = "$assetsBaseUrl${item.modelFile}"
            )
        }
    }

    /**
     * Obtiene la definición de mueble por ID de YOLO.
     */
    fun getFurnitureByYoloId(yoloId: Int): FurnitureDef? {
        val item = items.find { it.yoloId == yoloId } ?: return null
        return FurnitureDef(
            id = item.id,
            name = item.name,
            category = item.category,
            icon = item.icon,
            color = item.color,
            width = item.width,
            depth = item.depth,
            height = item.height,
            modelUrl = "$assetsBaseUrl${item.modelFile}"
        )
    }
}
