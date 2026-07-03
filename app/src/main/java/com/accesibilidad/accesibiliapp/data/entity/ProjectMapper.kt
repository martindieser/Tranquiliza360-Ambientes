package com.accesibilidad.accesibiliapp.data.entity

import com.accesibilidad.accesibiliapp.data.repository.CatalogItem
import kotlin.math.abs

object ProjectMapper {

    fun toScene(projectData: ProjectData, catalogMap: Map<String, CatalogItem>): Scene {
        // En el objeto Project del bridge cada floor indica un piso de la casa,
        // En este caso se limita la funcionalidad a un único piso, por lo cual basta con tomar el primero siempre
        val floor = projectData.floors.firstOrNull() ?: return Scene(emptyList())
        val wallMap = floor.walls.associate { it.id to mapWall(it) }

        // Agregar puertas a sus respectivas paredes
        floor.doors.forEach { dtoDoor ->
            wallMap[dtoDoor.wallId]?.addDoor(
                id = dtoDoor.id,
                width = dtoDoor.width,
                height = dtoDoor.height,
                positionOnWall = dtoDoor.position,
                swingDirection = if (dtoDoor.swingDirection == "right") SwingDirection.right else SwingDirection.left
            )
        }

        // Agregar ventanas a sus respectivas paredes
        floor.windows.forEach { dtoWindow ->
            wallMap[dtoWindow.wallId]?.addWindow(
                id = dtoWindow.id,
                width = dtoWindow.width,
                height = dtoWindow.height,
                sillHeight = dtoWindow.sillHeight,
                positionOnWall = dtoWindow.position
            )
        }

        val objects = floor.furniture.map { dtoFurniture ->
            mapFurnitureToRoomObject(dtoFurniture, catalogMap[dtoFurniture.catalogId])
        }

        val roomsList = mutableListOf<Room>()

        if (floor.rooms.isNotEmpty()) {
            floor.rooms.forEach { dtoRoom ->
                val roomWalls = dtoRoom.walls.mapNotNull { wallMap[it] }

                // Filtrar muebles que caen dentro del polígono de esta habitación
                val roomObjects = objects.filter { obj ->
                    isPointInRoom(Point2D(obj.pos.x, obj.pos.y), roomWalls)
                }

                roomsList.add(
                    Room(
                        id = dtoRoom.id,
                        objects = roomObjects,
                        walls = roomWalls
                    )
                )
            }
        }

        return Scene(rooms = roomsList)
    }

    private fun mapWall(dtoWall: OpenFloorWall): Wall {
        android.util.Log.d("ProjectMapper", "Mapeando Pared: ${dtoWall.id} desde (${dtoWall.start.x}, ${dtoWall.start.y}) hasta (${dtoWall.end.x}, ${dtoWall.end.y})")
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
        
        android.util.Log.d("ProjectMapper", "Mapeando Mueble: ${dtoFurniture.id} (${dtoFurniture.catalogId}) en (x=${dtoFurniture.position.x}, y=${dtoFurniture.position.y}, z=${dtoFurniture.elevation})")

        return RoomObject(
            id = dtoFurniture.id,
            catalogId = dtoFurniture.catalogId,
            pos = Point3D(dtoFurniture.position.x, dtoFurniture.position.y, dtoFurniture.elevation),
            rotation = dtoFurniture.rotation,
            width = defaultWidth * abs(scaleX),
            height = defaultHeight * abs(scaleY),
            depth = defaultDepth * abs(scaleZ),
            flipX = scaleX < 0,
            flipY = scaleY < 0
        )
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