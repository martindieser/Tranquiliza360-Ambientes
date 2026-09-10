package com.accesibilidad.accesibiliapp.data.models

import com.accesibilidad.accesibiliapp.data.heuristicas.Specification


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
    fun centroid(): Point3D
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
    override fun heightFromFloor() = pos.z + height // Puede variar si hay rotación en el eje X o Y

    override fun centroid(): Point3D {
        // En OpenFloor y los editores 3D estándar, la posición (pos.x, pos.y) representa el centro de la base
        // del objeto en el plano horizontal (XY), mientras que pos.z (elevación) es la base inferior.
        // Por tanto, el centroide 3D tiene las mismas coordenadas XY y su Z se desplaza a la mitad de su altura.
        return Point3D(pos.x, pos.y, pos.z + height / 2.0)
    }
}

enum class SwingDirection { left, right }

data class Window (
    override val id: String,
    val width: Double,
    val height: Double,
    val sillHeight: Double,
    val absolutePosition: Point3D,
    val positionOnWall: Double,
    )  : SpatialElement {
    override val catalogId = "window"
    override fun position() = absolutePosition
    override fun dimensions() = Dimensions(width, height, depth = 0.0)
    override fun heightFromFloor() = sillHeight  // las puertas arrancan del suelo

    override fun centroid(): Point3D {
        // La absolutePosition es el centro de la ventana en la base de la pared (z = 0)
        // El centroide real en el eje Z estará a la altura del antepecho (sillHeight) más la mitad de la altura de la ventana
        return Point3D(absolutePosition.x, absolutePosition.y, sillHeight + height / 2.0)
    }
}

data class Door (
    override val id: String,
    val width: Double,
    val height: Double,
    val absolutePosition: Point3D,
    val swingDirection: SwingDirection,
    val flipSide: Boolean,
) : SpatialElement {
    override val catalogId = "door"
    override fun position() = absolutePosition
    override fun dimensions() = Dimensions(width, height, depth = 0.0)
    override fun heightFromFloor() = 0.0  // las puertas arrancan del suelo

    override fun centroid(): Point3D {
        // La absolutePosition es el centro de la puerta en la base de la pared (z = 0)
        // El centroide real en el eje Z estará a la mitad de la altura de la puerta
        return Point3D(absolutePosition.x, absolutePosition.y, height / 2.0)
    }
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
        flipSide: Boolean,
    ): Door {
        val door = Door(
            id = id,
            width = width,
            height = height,
            swingDirection = swingDirection,
            flipSide = flipSide,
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
            positionOnWall = positionOnWall,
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
    private val id: String,
    private val objects: List<RoomObject>,
    private val walls: List<Wall>
) {
    // Devuelve de forma unificada todos los elementos espaciales de la habitación (muebles, puertas y ventanas)
    val elements: List<SpatialElement> by lazy {
        objects + walls.flatMap { it.doors + it.windows }
    }
    fun query(spec: Specification<SpatialElement>): List<SpatialElement> {
        return elements.filter { spec.isSatisfiedBy(it) }
    }
}


class Scene (
    private val rooms: List<Room>,
) {

    @JvmName("queryRooms")
    fun query(spec: Specification<Room>): List<Room> {
        return rooms.filter { spec.isSatisfiedBy(it) }
    }

    @JvmName("queryElements")
    fun query(spec: Specification<SpatialElement>): List<SpatialElement> {
        return rooms.flatMap { it.query(spec) }
    }
}