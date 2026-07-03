package com.accesibilidad.accesibiliapp.data.entity

import kotlinx.serialization.Serializable

@Serializable
data class Point2D(val x: Double, val y: Double)

@Serializable
data class Point3D(val x: Double, val y: Double, val z: Double)

@Serializable
data class OpenFloorWall(
    val id: String,
    val start: Point2D,
    val end: Point2D,
    val thickness: Double,
    val height: Double,
    val color: String
)

@Serializable
data class OpenFloorDoor(
    val id: String,
    val wallId: String,
    val position: Double,
    val width: Double,
    val height: Double,
    val type: String,
    val swingDirection: String,
    val flipSide: Boolean
)

@Serializable
data class OpenFloorWindow(
    val id: String,
    val wallId: String,
    val position: Double,
    val width: Double,
    val height: Double,
    val sillHeight: Double,
    val type: String
)

@Serializable
data class OpenFloorFurniture(
    val id: String,
    val catalogId: String,
    val position: Point2D,
    val rotation: Double,
    val elevation: Double,
    val scale: Point3D,
    val wallAttached: Boolean? = null,
    val wallId: String? = null,
    val positionOnWall: Double? = null,
    val wallSide: String? = null
)

@Serializable
data class OpenFloorStairs(
    val id: String,
    val position: Point2D,
    val rotation: Double,
    val width: Double,
    val depth: Double,
    val height: Double,
    val riserCount: Int,
    val direction: String,
    val stairType: String
)

@Serializable
data class OpenFloorRoom(
    val id: String,
    val name: String = "",
    val walls: List<String> = emptyList(),
    val floorTexture: String? = null,
    val area: Double? = null
)

@Serializable
data class Floor(
    val id: String,
    val name: String,
    val level: Int,
    val walls: List<OpenFloorWall> = emptyList(),
    val rooms: List<OpenFloorRoom> = emptyList(),
    val doors: List<OpenFloorDoor> = emptyList(),
    val windows: List<OpenFloorWindow> = emptyList(),
    val furniture: List<OpenFloorFurniture> = emptyList(),
    val stairs: List<OpenFloorStairs> = emptyList(),
    val columns: List<String> = emptyList(),
    val guides: List<String> = emptyList(),
    val measurements: List<String> = emptyList(),
    val annotations: List<String> = emptyList(),
    val textAnnotations: List<String> = emptyList(),
    val groups: List<String> = emptyList()
)

@Serializable
data class ProjectData(
    val id: String,
    val name: String,
    val floors: List<Floor>,
    val activeFloorId: String?,
    val createdAt: String? = null,
    val updatedAt: String? = null
)