package com.accesibilidad.accesibiliapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FurnitureDef(
    val id: String,
    val name: String,
    val category: String,
    val icon: String,
    val color: String,
    val width: Int,   // en cm
    val depth: Int,   // en cm
    val height: Int,  // en cm
    val modelUrl: String? = null // ej: "file:///android_asset/models/sofa.glb"
)

@Serializable
data class BridgeConfig(
    val viewMode: String = "2d",
    val readOnly: Boolean = false,
    val integrationMode: Boolean = true,
    val catalog: List<FurnitureDef> = emptyList()
)

object FurnitureCatalog {
    private const val ASSETS_BASE_URL = "https://appassets.androidplatform.net/assets/"

    val items = listOf(
        FurnitureDef(
            id = "chair_01",
            name = "Silla Estándar",
            category = "Muebles",
            icon = "🪑",
            color = "#FF5722",
            width = 50,
            depth = 50,
            height = 90,
            modelUrl = "${ASSETS_BASE_URL}models/chair.glb"
        ),
        FurnitureDef(
            id = "sofa_01",
            name = "Sofá Lounge",
            category = "Muebles",
            icon = "🛋️",
            color = "#3F51B5",
            width = 180,
            depth = 90,
            height = 80,
            modelUrl = "${ASSETS_BASE_URL}models/loungeSofa.glb"
        ),
        FurnitureDef(
            id = "bed_01",
            name = "Cama Matrimonial",
            category = "Dormitorio",
            icon = "🛏️",
            color = "#9C27B0",
            width = 200,
            depth = 150,
            height = 60,
            modelUrl = "${ASSETS_BASE_URL}models/bedDouble.glb"
        ),
        FurnitureDef(
            id = "table_01",
            name = "Mesa de Comedor",
            category = "Muebles",
            icon = "Table",
            color = "#795548",
            width = 120,
            depth = 80,
            height = 75,
            modelUrl = "${ASSETS_BASE_URL}models/table.glb"
        ),
        FurnitureDef(
            id = "fridge_01",
            name = "Refrigerador",
            category = "Cocina",
            icon = "❄️",
            color = "#607D8B",
            width = 70,
            depth = 70,
            height = 180,
            modelUrl = "${ASSETS_BASE_URL}models/kitchenFridge.glb"
        ),
        FurnitureDef(
            id = "toilet_01",
            name = "Inodoro",
            category = "Baño",
            icon = "🚽",
            color = "#E91E63",
            width = 45,
            depth = 70,
            height = 80,
            modelUrl = "${ASSETS_BASE_URL}models/toilet.glb"
        ),
        FurnitureDef(
            id = "door_01",
            name = "Puerta",
            category = "Arquitectura",
            icon = "Door",
            color = "#9E9E9E",
            width = 90,
            depth = 10,
            height = 210,
            modelUrl = "${ASSETS_BASE_URL}models/doorway.glb"
        )
    )

    /**
     * Maps a YOLO label to a furniture ID from the catalog.
     */
    fun mapLabelToId(label: String): String? {
        return when (label.lowercase()) {
            "chair", "silla" -> "chair_01"
            "couch", "sofa", "sofá" -> "sofa_01"
            "bed", "cama" -> "bed_01"
            "table", "mesa" -> "table_01"
            "refrigerator", "nevera", "heladera" -> "fridge_01"
            "toilet", "inodoro" -> "toilet_01"
            "door", "puerta" -> "door_01"
            "ramp", "rampa" -> "ramp_01"
            else -> null
        }
    }

    fun getItemById(id: String): FurnitureDef? = items.find { it.id == id }
}
