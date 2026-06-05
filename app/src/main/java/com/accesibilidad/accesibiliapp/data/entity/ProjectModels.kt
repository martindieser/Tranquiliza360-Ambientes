package com.accesibilidad.accesibiliapp.data.entity

import kotlinx.serialization.Serializable

@Serializable
data class Point2D(val x: Double, val y: Double)

@Serializable
data class Point3D(val x: Double, val y: Double, val z: Double)

@Serializable
data class Wall(
    val id: String,
    val start: Point2D,
    val end: Point2D,
    val thickness: Double,
    val height: Double,
    val color: String
)

@Serializable
data class Door(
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
data class Window(
    val id: String,
    val wallId: String,
    val position: Double,
    val width: Double,
    val height: Double,
    val sillHeight: Double,
    val type: String
)

@Serializable
data class Furniture(
    val id: String,
    val catalogId: String,
    val position: Point2D,
    val rotation: Double,
    val scale: Point3D
)

@Serializable
data class Stairs(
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
data class Floor(
    val id: String,
    val name: String,
    val level: Int,
    val walls: List<Wall> = emptyList(),
    val rooms: List<String> = emptyList(),
    val doors: List<Door> = emptyList(),
    val windows: List<Window> = emptyList(),
    val furniture: List<Furniture> = emptyList(),
    val stairs: List<Stairs> = emptyList(),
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
