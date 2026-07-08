package com.accesibilidad.accesibiliapp.data.entity

import android.util.Log
import com.accesibilidad.accesibiliapp.data.repository.CatalogItem
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProjectMapperTest {

    private val catalogMap = emptyMap<String, CatalogItem>()

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun testSingleRoomDetection() {
        // Cuadrado de 100x100
        val wall1 = OpenFloorWall("w1", Point2D(0.0, 0.0), Point2D(100.0, 0.0), 15.0, 280.0, "#444444")
        val wall2 = OpenFloorWall("w2", Point2D(100.0, 0.0), Point2D(100.0, 100.0), 15.0, 280.0, "#444444")
        val wall3 = OpenFloorWall("w3", Point2D(100.0, 100.0), Point2D(0.0, 100.0), 15.0, 280.0, "#444444")
        val wall4 = OpenFloorWall("w4", Point2D(0.0, 100.0), Point2D(0.0, 0.0), 15.0, 280.0, "#444444")

        // Mueble adentro
        val furniture = OpenFloorFurniture(
            id = "f1",
            catalogId = "chair",
            position = Point2D(50.0, 50.0),
            rotation = 0.0,
            elevation = 0.0,
            scale = Point3D(1.0, 1.0, 1.0)
        )

        val floor = Floor(
            id = "floor_1",
            name = "Ground Floor",
            level = 0,
            walls = listOf(wall1, wall2, wall3, wall4),
            furniture = listOf(furniture)
        )

        val projectData = ProjectData("proj_1", "Test Project", listOf(floor), "floor_1")

        val scene = ProjectMapper.toScene(projectData, catalogMap)

        // Debería detectar exactamente 1 habitación cerrada
        assertEquals(1, scene.rooms.size)
        val room = scene.rooms.first()
        assertTrue(room.id.contains("room"))
        assertEquals(4, room.walls.size)
        assertEquals(1, room.objects.size)
        assertEquals("f1", room.objects.first().id)
    }

    @Test
    fun testTwoContiguousRooms() {
        // Habitación 1: (0,0) a (100,100)
        val wall1 = OpenFloorWall("w1", Point2D(0.0, 0.0), Point2D(100.0, 0.0), 15.0, 280.0, "#444444")
        val wall2 = OpenFloorWall("w2", Point2D(100.0, 0.0), Point2D(100.0, 100.0), 15.0, 280.0, "#444444") // Pared divisoria
        val wall3 = OpenFloorWall("w3", Point2D(100.0, 100.0), Point2D(0.0, 100.0), 15.0, 280.0, "#444444")
        val wall4 = OpenFloorWall("w4", Point2D(0.0, 100.0), Point2D(0.0, 0.0), 15.0, 280.0, "#444444")

        // Habitación 2: (100,0) a (200,100) contigua a la primera
        val wall5 = OpenFloorWall("w5", Point2D(100.0, 0.0), Point2D(200.0, 0.0), 15.0, 280.0, "#444444")
        val wall6 = OpenFloorWall("w6", Point2D(200.0, 0.0), Point2D(200.0, 100.0), 15.0, 280.0, "#444444")
        val wall7 = OpenFloorWall("w7", Point2D(200.0, 100.0), Point2D(100.0, 100.0), 15.0, 280.0, "#444444")

        // Mueble 1 en habitación 1, mueble 2 en habitación 2
        val furniture1 = OpenFloorFurniture("f1", "chair", Point2D(50.0, 50.0), 0.0, 0.0, Point3D(1.0, 1.0, 1.0))
        val furniture2 = OpenFloorFurniture("f2", "table", Point2D(150.0, 50.0), 0.0, 0.0, Point3D(1.0, 1.0, 1.0))

        val floor = Floor(
            id = "floor_1",
            name = "Ground Floor",
            level = 0,
            walls = listOf(wall1, wall2, wall3, wall4, wall5, wall6, wall7),
            furniture = listOf(furniture1, furniture2)
        )

        val projectData = ProjectData("proj_1", "Test Project", listOf(floor), "floor_1")

        val scene = ProjectMapper.toScene(projectData, catalogMap)

        // Debería detectar exactamente 2 habitaciones
        assertEquals(2, scene.rooms.size)

        val room1 = scene.rooms.first { r -> r.objects.any { it.id == "f1" } }
        val room2 = scene.rooms.first { r -> r.objects.any { it.id == "f2" } }

        // La pared divisoria w2 debe ser compartida por ambas
        assertTrue(room1.walls.any { it.id == "w2" })
        assertTrue(room2.walls.any { it.id == "w2" })
    }

    @Test
    fun testDanglingWallsAndOutsideFurniture() {
        // Cuadrado (0,0) a (100,100)
        val wall1 = OpenFloorWall("w1", Point2D(0.0, 0.0), Point2D(100.0, 0.0), 15.0, 280.0, "#444444")
        val wall2 = OpenFloorWall("w2", Point2D(100.0, 0.0), Point2D(100.0, 100.0), 15.0, 280.0, "#444444")
        val wall3 = OpenFloorWall("w3", Point2D(100.0, 100.0), Point2D(0.0, 100.0), 15.0, 280.0, "#444444")
        val wall4 = OpenFloorWall("w4", Point2D(0.0, 100.0), Point2D(0.0, 0.0), 15.0, 280.0, "#444444")

        // Pared suelta (dangling wall)
        val wallDangling = OpenFloorWall("wd", Point2D(100.0, 100.0), Point2D(150.0, 100.0), 15.0, 280.0, "#444444")

        // Muebles: f1 adentro, f2 afuera en el patio
        val furniture1 = OpenFloorFurniture("f1", "chair", Point2D(50.0, 50.0), 0.0, 0.0, Point3D(1.0, 1.0, 1.0))
        val furniture2 = OpenFloorFurniture("f2", "bench", Point2D(200.0, 200.0), 0.0, 0.0, Point3D(1.0, 1.0, 1.0))

        val floor = Floor(
            id = "floor_1",
            name = "Ground Floor",
            level = 0,
            walls = listOf(wall1, wall2, wall3, wall4, wallDangling),
            furniture = listOf(furniture1, furniture2)
        )

        val projectData = ProjectData("proj_1", "Test Project", listOf(floor), "floor_1")

        val scene = ProjectMapper.toScene(projectData, catalogMap)

        // Debería detectar 2 habitaciones en total: la cerrada y la zona común/general
        assertEquals(2, scene.rooms.size)

        val closedRoom = scene.rooms.first { r -> r.id.contains("room") }
        val generalRoom = scene.rooms.first { r -> r.id.contains("general") }

        // La cerrada tiene 4 paredes y f1
        assertEquals(4, closedRoom.walls.size)
        assertEquals(1, closedRoom.objects.size)
        assertEquals("f1", closedRoom.objects.first().id)

        // La general tiene la pared suelta y f2
        assertEquals(1, generalRoom.walls.size)
        assertEquals("wd", generalRoom.walls.first().id)
        assertEquals(1, generalRoom.objects.size)
        assertEquals("f2", generalRoom.objects.first().id)
    }
}