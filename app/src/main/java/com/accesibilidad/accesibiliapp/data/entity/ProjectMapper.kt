package com.accesibilidad.accesibiliapp.data.entity

import com.accesibilidad.accesibiliapp.data.repository.CatalogItem
import kotlin.math.abs

object ProjectMapper {

    fun toScene(floors: List<Floor>, catalogMap: Map<String, CatalogItem>): Scene {
        val rooms = floors.map { floor ->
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

            Room(
                id = floor.id,
                objects = objects,
                walls = wallMap.values.toList()
            )
        }

        return Scene(rooms = rooms)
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
}
