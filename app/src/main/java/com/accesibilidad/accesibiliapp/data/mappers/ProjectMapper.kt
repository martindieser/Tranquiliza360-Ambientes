package com.accesibilidad.accesibiliapp.data.mappers

import android.util.Log
import com.accesibilidad.accesibiliapp.data.models.Door
import com.accesibilidad.accesibiliapp.data.models.OpenFloorFurniture
import com.accesibilidad.accesibiliapp.data.models.OpenFloorWall
import com.accesibilidad.accesibiliapp.data.models.Point2D
import com.accesibilidad.accesibiliapp.data.models.Point3D
import com.accesibilidad.accesibiliapp.data.models.ProjectData
import com.accesibilidad.accesibiliapp.data.models.Room
import com.accesibilidad.accesibiliapp.data.models.RoomObject
import com.accesibilidad.accesibiliapp.data.models.Scene
import com.accesibilidad.accesibiliapp.data.models.SpatialElement
import com.accesibilidad.accesibiliapp.data.models.SwingDirection
import com.accesibilidad.accesibiliapp.data.models.Wall
import com.accesibilidad.accesibiliapp.data.repository.CatalogItem
import kotlin.math.abs
import kotlin.math.sqrt

object ProjectMapper {

    fun toScene(projectData: ProjectData, catalogMap: Map<String, CatalogItem>): Scene {
        Log.d("ProjectMapper", "Iniciando mapeo de ProjectData a Scene. ID del Proyecto: ${projectData.id}, Nombre: ${projectData.name}")

        // En el objeto Project del bridge cada floor indica un piso de la casa,
        // En este caso se limita la funcionalidad a un único piso, por lo cual basta con tomar el primero siempre
        val floor = projectData.floors.firstOrNull()
        if (floor == null) {
            Log.w("ProjectMapper", "El proyecto no contiene pisos. Retornando escena vacía.")
            return Scene(emptyList())
        }

        Log.d("ProjectMapper", "Mapeando piso principal: ${floor.id} (Nombre: ${floor.name}, Nivel: ${floor.level})")
        Log.d("ProjectMapper", "Piso contiene: ${floor.walls.size} paredes, ${floor.doors.size} puertas, ${floor.windows.size} ventanas, ${floor.furniture.size} muebles, ${floor.rooms.size} habitaciones.")

        val wallMap = floor.walls.associate { it.id to mapWall(it) }

        // Agregar puertas a sus respectivas paredes
        floor.doors.forEach { dtoDoor ->
            val wall = wallMap[dtoDoor.wallId]
            if (wall != null) {
                val swingDir = if (dtoDoor.swingDirection == "right") SwingDirection.right else SwingDirection.left
                val door = wall.addDoor(
                    id = dtoDoor.id,
                    width = dtoDoor.width,
                    height = dtoDoor.height,
                    positionOnWall = dtoDoor.position,
                    swingDirection = swingDir,
                    flipSide = dtoDoor.flipSide
                )
                Log.d("ProjectMapper", "  + Puerta agregada a pared '${wall.id}': ID=${door.id}, width=${door.width}, height=${door.height}, swing=${door.swingDirection}, flipSide=${door.flipSide}")
            } else {
                Log.w("ProjectMapper", "  ! No se encontró la pared '${dtoDoor.wallId}' para la puerta '${dtoDoor.id}'")
            }
        }

        // Agregar ventanas a sus respectivas paredes
        floor.windows.forEach { dtoWindow ->
            val wall = wallMap[dtoWindow.wallId]
            if (wall != null) {
                val window = wall.addWindow(
                    id = dtoWindow.id,
                    width = dtoWindow.width,
                    height = dtoWindow.height,
                    sillHeight = dtoWindow.sillHeight,
                    positionOnWall = dtoWindow.position
                )
                Log.d("ProjectMapper", "  + Ventana agregada a pared '${wall.id}': ID=${window.id}, width=${window.width}, height=${window.height}, sillHeight=${window.sillHeight}")
            } else {
                Log.w("ProjectMapper", "  ! No se encontró la pared '${dtoWindow.wallId}' para la ventana '${dtoWindow.id}'")
            }
        }

        val objects = floor.furniture.map { dtoFurniture ->
            mapFurnitureToRoomObject(dtoFurniture, catalogMap[dtoFurniture.catalogId])
        }

        val roomsList = mutableListOf<Room>()

        if (floor.rooms.isNotEmpty()) {
            val doorPositions = floor.doors.associate { it.id to it.position }
            val windowPositions = floor.windows.associate { it.id to it.position }

            floor.rooms.forEach { dtoRoom ->
                val originalRoomWalls = dtoRoom.walls.mapNotNull { wallMap[it] }

                Log.d("ProjectMapper", "Procesando habitación: ${dtoRoom.id} (Nombre: '${dtoRoom.name}'). Paredes de la habitación: ${dtoRoom.walls.joinToString()}")

                val roomWalls = originalRoomWalls.map { sharedWall ->
                    val localWall = Wall(
                        id = sharedWall.id,
                        thickness = sharedWall.thickness,
                        startPoint = sharedWall.startPoint,
                        endPoint = sharedWall.endPoint
                    )

                    sharedWall.doors.forEach { door ->
                        val belongs = isElementInRoom(door, sharedWall, originalRoomWalls)
                        Log.d("ProjectMapper", "  - Verificando Puerta '${door.id}' en pared '${sharedWall.id}': ¿Pertenece a '${dtoRoom.id}'? $belongs")
                        if (belongs) {
                            val posOnWall = doorPositions[door.id] ?: 0.0
                            localWall.addDoor(
                                id = door.id,
                                width = door.width,
                                height = door.height,
                                positionOnWall = posOnWall,
                                swingDirection = door.swingDirection,
                                flipSide = door.flipSide
                            )
                        }
                    }

                    sharedWall.windows.forEach { window ->
                        val belongs = isElementInRoom(window, sharedWall, originalRoomWalls)
                        Log.d("ProjectMapper", "  - Verificando Ventana '${window.id}' en pared '${sharedWall.id}': ¿Pertenece a '${dtoRoom.id}'? $belongs")
                        if (belongs) {
                            val posOnWall = windowPositions[window.id] ?: 0.0
                            localWall.addWindow(
                                id = window.id,
                                width = window.width,
                                height = window.height,
                                sillHeight = window.sillHeight,
                                positionOnWall = posOnWall
                            )
                        }
                    }

                    localWall
                }

                // Filtrar muebles que caen dentro del polígono de esta habitación
                val roomObjects = objects.filter { obj ->
                    val inside = isPointInRoom(Point2D(obj.pos.x, obj.pos.y), roomWalls)
                    Log.d("ProjectMapper", "  - Mueble '${obj.id}' (${obj.catalogId}) en (${obj.pos.x}, ${obj.pos.y}): ¿Está en la habitación '${dtoRoom.id}'? $inside")
                    inside
                }

                val doorsInRoom = roomWalls.flatMap { it.doors }
                val windowsInRoom = roomWalls.flatMap { it.windows }

                Log.d(
                    "ProjectMapper",
                    "Habitación '${dtoRoom.id}' ('${dtoRoom.name}') creada exitosamente con: " +
                    "${roomWalls.size} paredes, " +
                    "${doorsInRoom.size} puertas (${doorsInRoom.joinToString { it.id }}), " +
                    "${windowsInRoom.size} ventanas (${windowsInRoom.joinToString { it.id }}), " +
                    "${roomObjects.size} muebles (${roomObjects.joinToString { "${it.id}(${it.catalogId})" }})."
                )

                roomsList.add(
                    Room(
                        id = dtoRoom.id,
                        objects = roomObjects,
                        walls = roomWalls
                    )
                )
            }
        } else {
            Log.w("ProjectMapper", "No se definieron habitaciones en el piso '${floor.id}'.")
        }

        val scene = Scene(rooms = roomsList)
        Log.d("ProjectMapper", "Mapeo finalizado. Escena creada con ${roomsList.size} habitaciones.")
        return scene
    }

    private fun mapWall(dtoWall: OpenFloorWall): Wall {
        Log.d("ProjectMapper", "Mapeando Pared: ${dtoWall.id} desde (${dtoWall.start.x}, ${dtoWall.start.y}) hasta (${dtoWall.end.x}, ${dtoWall.end.y})")
        return Wall(
            id = dtoWall.id,
            thickness = dtoWall.thickness,
            startPoint = Point3D(dtoWall.start.x, dtoWall.start.y, 0.0),
            endPoint = Point3D(dtoWall.end.x, dtoWall.end.y, 0.0)
        )
    }

    private fun mapFurnitureToRoomObject(dtoFurniture: OpenFloorFurniture, catalogItem: CatalogItem?): RoomObject {
        val defaultWidth = catalogItem?.width?.toDouble() ?: 1.0
        val defaultHeight = catalogItem?.height?.toDouble() ?: 1.0
        val defaultDepth = catalogItem?.depth?.toDouble() ?: 1.0

        val scaleX = dtoFurniture.scale.x
        val scaleY = dtoFurniture.scale.y
        val scaleZ = dtoFurniture.scale.z

        Log.d("ProjectMapper", "Mapeando Mueble: ${dtoFurniture.id} (${dtoFurniture.catalogId}) en (x=${dtoFurniture.position.x}, y=${dtoFurniture.position.y}, z=${dtoFurniture.elevation})")

        return RoomObject(
            id = dtoFurniture.id,
            catalogId = dtoFurniture.catalogId,
            pos = Point3D(dtoFurniture.position.x, dtoFurniture.position.y, dtoFurniture.elevation),
            rotation = dtoFurniture.rotation,
            width = defaultWidth * abs(scaleX),
            height = defaultHeight * abs(scaleZ),
            depth = defaultDepth * abs(scaleY),
            flipX = scaleX < 0,
            flipY = scaleY < 0
        )
    }

    private fun isElementInRoom(elem: SpatialElement, wall: Wall, roomWalls: List<Wall>): Boolean {
        val pos = elem.position()
        val dx = wall.endPoint.x - wall.startPoint.x
        val dy = wall.endPoint.y - wall.startPoint.y
        val len = sqrt(dx * dx + dy * dy)
        if (len == 0.0) return false

        // Vector normal perpendicular a la pared escalado a 10 cm
        val nx = -dy / len * 10.0
        val ny = dx / len * 10.0

        if (elem is Door) {
            return if (elem.flipSide) {
                isPointInRoom(Point2D(pos.x - nx, pos.y - ny), roomWalls)
            } else {
                isPointInRoom(Point2D(pos.x + nx, pos.y + ny), roomWalls)
            }
        }

        return isPointInRoom(Point2D(pos.x + nx, pos.y + ny), roomWalls) ||
               isPointInRoom(Point2D(pos.x - nx, pos.y - ny), roomWalls)
    }

    private fun isPointInRoom(point: Point2D, roomWalls: List<Wall>): Boolean {
        var isInside = false
        for (wall in roomWalls) {
            val vi = wall.startPoint
            val vj = wall.endPoint
            // Algoritmo de Ray-Casting directo sobre los segmentos de las paredes de la habitación
            if (((vi.y > point.y) != (vj.y > point.y)) &&
                (point.x < (vj.x - vi.x) * (point.y - vi.y) / (vj.y - vi.y) + vi.x)
            ) {
                isInside = !isInside
            }
        }
        return isInside
    }
}