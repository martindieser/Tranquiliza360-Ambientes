package com.accesibilidad.accesibiliapp.data.repository

import android.content.res.AssetManager
import android.util.Log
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
    val modelFile: String,
    val wallAttached: Boolean = false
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
    val modelUrl: String? = null,
    val wallAttached: Boolean = false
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
    private val assetManager: AssetManager
) {
    private val TAG = "CatalogRepository"
    private val json = Json { ignoreUnknownKeys = true }
    private val assetsBaseUrl = "https://appassets.androidplatform.net/assets/models/"
    
    val items: List<CatalogItem> by lazy {
        try {
            Log.d(TAG, "Cargando catálogo desde assets...")
            val jsonString = assetManager.open("catalog.json").bufferedReader().use { it.readText() }
            val decoded = json.decodeFromString<List<CatalogItem>>(jsonString)
            Log.d(TAG, "Catálogo cargado exitosamente. Items decodificados: ${decoded.size}")
            decoded
        } catch (e: Exception) {
            Log.e(TAG, "Error al cargar el catálogo desde assets", e)
            emptyList()
        }
    }

    /**
     * Devuelve la lista de labels para YOLO en el orden de sus IDs.
     */
    fun getLabelsForYolo(): List<String> {
        Log.d(TAG, "Obteniendo labels para YOLO...")
        if (items.isEmpty()) {
            Log.w(TAG, "El catálogo está vacío al intentar obtener labels para YOLO")
            return emptyList()
        }
        val maxId = items.maxOf { it.yoloId }
        val labels = MutableList(maxId + 1) { "unknown" }
        items.forEach { labels[it.yoloId] = it.yoloLabel }
        Log.d(TAG, "Labels generadas para YOLO: ${labels.size} labels (Max ID: $maxId)")
        return labels
    }

    /**
     * Devuelve el catálogo formateado para el WebView (Svelte).
     * Opcionalmente filtra por etiquetas detectadas.
     */
    fun getBridgeCatalog(filterLabels: Set<String> = emptySet()): List<FurnitureDef> {
        Log.d(TAG, "Obteniendo catálogo para bridge con filtros: $filterLabels")
        val itemsToFormat = if (filterLabels.isEmpty()) {
            items
        } else {
            items.filter { it.yoloLabel in filterLabels }
        }

        val bridgeCatalog = itemsToFormat.map { item ->
            FurnitureDef(
                id = item.id,
                name = item.name,
                category = item.category,
                icon = item.icon,
                color = item.color,
                width = item.width,
                depth = item.depth,
                height = item.height,
                modelUrl = "$assetsBaseUrl${item.modelFile}",
                wallAttached = item.wallAttached
            )
        }
        Log.d(TAG, "Catálogo para bridge generado: ${bridgeCatalog.size} items devueltos")
        return bridgeCatalog
    }

    /**
     * Obtiene la definición de mueble por ID de YOLO.
     */
    fun getFurnitureByYoloId(yoloId: Int): FurnitureDef? {
        Log.d(TAG, "Buscando mueble para YOLO ID: $yoloId")
        val item = items.find { it.yoloId == yoloId }
        if (item == null) {
            Log.w(TAG, "No se encontró ningún mueble con YOLO ID: $yoloId")
            return null
        }
        Log.d(TAG, "Mueble encontrado para YOLO ID $yoloId: ${item.name} (${item.id})")
        return FurnitureDef(
            id = item.id,
            name = item.name,
            category = item.category,
            icon = item.icon,
            color = item.color,
            width = item.width,
            depth = item.depth,
            height = item.height,
            modelUrl = "$assetsBaseUrl${item.modelFile}",
            wallAttached = item.wallAttached
        )
    }
}