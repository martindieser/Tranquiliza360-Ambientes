package com.accesibilidad.accesibiliapp.data.entity

import kotlin.math.pow


data class Dimensions(
    val width: Double,
    val height: Double,
    val depth: Double,
)

interface SpatialElement {
    val id: String
    val catalogId: String       // para identificar tipo en existencia/riesgo

    fun position(): Point3D
    fun dimensions(): Dimensions
    fun heightFromFloor(): Double   // posicionamiento respecto del suelo
}

data class RoomObject(
    override val id: String,
    override val catalogId: String,
    val pos: Point3D,
    val rotation: Double,

    val width: Double,
    val height: Double,
    val depth: Double,

    val flipX: Boolean,
    val flipY: Boolean,

) : SpatialElement {
    override fun position() = pos
    override fun dimensions() = Dimensions(width, height, depth)
    override fun heightFromFloor() = pos.z
}

enum class SwingDirection { left, right }

data class Window (
    override val id: String,
    val width: Double,
    val height: Double,
    val sillHeight: Double,
    val absolutePosition: Point3D,
    )  : SpatialElement {
    override val catalogId = "window"
    override fun position() = absolutePosition
    override fun dimensions() = Dimensions(width, height, depth = 0.0)
    override fun heightFromFloor() = sillHeight  // las puertas arrancan del suelo
}

data class Door (
    override val id: String,
    val width: Double,
    val height: Double,
    val absolutePosition: Point3D,
    val swingDirection: SwingDirection,
) : SpatialElement {
    override val catalogId = "door"
    override fun position() = absolutePosition
    override fun dimensions() = Dimensions(width, height, depth = 0.0)
    override fun heightFromFloor() = 0.0  // las puertas arrancan del suelo
}

class Wall (
    val id: String,
    val thickness: Double,
    val startPoint: Point3D,
    val endPoint: Point3D,
) {
    private val _doors = mutableListOf<Door>()
    private val _windows = mutableListOf<Window>()
    val doors : List<Door> get() = _doors
    val windows: List<Window> get() = _windows


    fun addDoor(
        id: String,
        width: Double,
        height: Double,
        positionOnWall: Double,
        swingDirection: SwingDirection,
    ): Door {
        val door = Door(
            id = id,
            width = width,
            height = height,
            swingDirection = swingDirection,
            absolutePosition = absolutePositionAt(positionOnWall),
        )
        _doors.add(door)
        return door
    }

    fun addWindow(
        id: String,
        width: Double,
        height: Double,
        sillHeight: Double,
        positionOnWall: Double,
    ): Window {
        val window = Window(
            id = id,
            width = width,
            height = height,
            sillHeight = sillHeight,
            absolutePosition = absolutePositionAt(positionOnWall),
        )
        _windows.add(window)
        return window
    }

    private fun absolutePositionAt(offset: Double): Point3D {
        val dx = endPoint.x - startPoint.x
        val dy = endPoint.y - startPoint.y
        // El offset ya viene como un ratio (0 a 1) desde el editor web
        val ratio = offset
        return Point3D(
            x = startPoint.x + dx * ratio,
            y = startPoint.y + dy * ratio,
            z = 0.0,
        )
    }
};


data class Room (
    val id: String,
    val objects: List<RoomObject>,
    val walls: List<Wall>
)


object DistanceCalculator {
    fun distanceBetween(a: SpatialElement, b: SpatialElement): Double {
        val dx = a.position().x - b.position().x
        val dy = a.position().y - b.position().y
        val dz = a.position().z - b.position().z
        return Math.sqrt(dx*dx + dy*dy + dz*dz)
    }
    fun distanceToWall(point: Point3D, wall: Wall): Double {
        val ax = wall.startPoint.x;  val ay = wall.startPoint.y
        val bx = wall.endPoint.x;    val by = wall.endPoint.y
        val px = point.x;            val py = point.y

        val dx = bx - ax;  val dy = by - ay
        val lenSq = dx*dx + dy*dy

        // t es qué tan "avanzado" sobre el segmento está el punto más cercano
        // si t=0 es el inicio, t=1 es el final, en el medio es algún punto intermedio
        val t = ((px - ax)*dx + (py - ay)*dy) / lenSq

        // clamp: si cae fuera del segmento, usamos el extremo más cercano
        val tClamped = t.coerceIn(0.0, 1.0)

        val closestX = ax + tClamped * dx
        val closestY = ay + tClamped * dy

        val distXY = Math.sqrt((px - closestX).pow(2) + (py - closestY).pow(2))
        // podés ignorar Z si todas las paredes están al mismo nivel
        return distXY
    }
}


class Scene (
    val rooms: List<Room>,
) {
    val allElements: List<SpatialElement>
        get() = rooms.flatMap { room ->
            val objects: List<SpatialElement> = room.objects
            val wallElements: List<SpatialElement> = room.walls.flatMap { wall ->
                wall.doors + wall.windows
            }
            objects + wallElements
        }


    // El elemento más cercano a uno dado
    fun nearestTo(element: SpatialElement): SpatialElement? =
        allElements
            .filter { it.id != element.id }
            .minByOrNull { DistanceCalculator.distanceBetween(element, it) }

    // Todos los elementos dentro de un radio
    fun elementsWithinRadius(element: SpatialElement, radius: Double): List<SpatialElement> =
        allElements
            .filter { it.id != element.id }
            .filter { DistanceCalculator.distanceBetween(element, it) <= radius }

}