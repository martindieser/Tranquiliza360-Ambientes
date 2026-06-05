package com.accesibilidad.accesibiliapp.data.entity

/**
 * Representa un objeto/mueble en el espacio con sus propiedades geométricas explícitas.
 */
data class RoomObject(
    val id: String,
    val type: String,
    val name: String,
    val position: Point2D,
    val rotation: Double,
    val scale: Point3D,
    val catalogId: String
)

/**
 * Representa una superficie o elemento arquitectónico.
 */
sealed class RoomSurface {
    abstract val id: String
    abstract val type: String
    abstract val name: String
    abstract val width: Double
    abstract val height: Double
}

/**
 * Representa una pared con sus puntos de inicio y fin.
 */
data class WallSurface(
    override val id: String,
    override val type: String = "wall",
    override val name: String = "Pared",
    override val width: Double, // Espesor de la pared
    override val height: Double,
    val startPoint: Point2D,
    val endPoint: Point2D
) : RoomSurface()

/**
 * Representa un vano o apertura en una pared (puerta o ventana).
 */
data class OpeningSurface(
    override val id: String,
    override val type: String, // "door" o "window"
    override val name: String,
    override val width: Double,
    override val height: Double,
    val positionOnWall: Double,
    val wallId: String
) : RoomSurface()

/**
 * Contexto enriquecido de un proyecto para la evaluación de heurísticas.
 */
class ContextProject(
    val objects: List<RoomObject>,
    val surfaces: List<RoomSurface>
) {
    companion object {
        fun fromFloors(floors: List<Floor>): ContextProject {
            val objects = mutableListOf<RoomObject>()
            val surfaces = mutableListOf<RoomSurface>()

            floors.forEach { floor ->
                // Mapear muebles
                floor.furniture.forEach { f ->
                    if (f.id.isNotEmpty()) {
                        objects.add(
                            RoomObject(
                                id = f.id,
                                type = f.catalogId,
                                name = f.catalogId,
                                position = f.position,
                                rotation = f.rotation,
                                scale = f.scale,
                                catalogId = f.catalogId
                            )
                        )
                    }
                }

                // Mapear puertas
                floor.doors.forEach { d ->
                    if (d.id.isNotEmpty()) {
                        surfaces.add(
                            OpeningSurface(
                                id = d.id,
                                type = "door",
                                name = "Puerta",
                                width = d.width,
                                height = d.height,
                                positionOnWall = d.position,
                                wallId = d.wallId
                            )
                        )
                    }
                }

                // Mapear ventanas
                floor.windows.forEach { w ->
                    if (w.id.isNotEmpty()) {
                        surfaces.add(
                            OpeningSurface(
                                id = w.id,
                                type = "window",
                                name = "Ventana",
                                width = w.width,
                                height = w.height,
                                positionOnWall = w.position,
                                wallId = w.wallId
                            )
                        )
                    }
                }

                // Mapear paredes
                floor.walls.forEach { wall ->
                    if (wall.id.isNotEmpty()) {
                        surfaces.add(
                            WallSurface(
                                id = wall.id,
                                width = wall.thickness,
                                height = wall.height,
                                startPoint = wall.start,
                                endPoint = wall.end
                            )
                        )
                    }
                }
            }

            return ContextProject(objects, surfaces)
        }
    }

    fun findObjectsByType(type: String): List<RoomObject> {
        return objects.filter { it.type == type }
    }

    fun findSurfacesByType(type: String): List<RoomSurface> {
        return surfaces.filter { it.type == type }
    }
}
