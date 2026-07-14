package com.accesibilidad.accesibiliapp

import android.content.res.AssetManager
import android.util.Log
import com.accesibilidad.accesibiliapp.data.entity.ProjectData
import com.accesibilidad.accesibiliapp.data.entity.ProjectMapper
import com.accesibilidad.accesibiliapp.data.repository.CatalogRepository
import com.accesibilidad.accesibiliapp.data.repository.RubricsLoader
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File

class HeuristicScenariosTest {

    private lateinit var assetsDir: File

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.v(any<String>(), any<String>()) } returns 0
        every { Log.d(any<String>(), any<String>()) } returns 0
        every { Log.i(any<String>(), any<String>()) } returns 0
        every { Log.w(any<String>(), any<String>()) } returns 0
        every { Log.e(any<String>(), any<String>()) } returns 0
        every { Log.e(any<String>(), any<String>(), any<Throwable>()) } returns 0

        // Localizar el directorio de assets dinámicamente según el directorio de trabajo del test
        assetsDir = if (File("src/main/assets").exists()) {
            File("src/main/assets")
        } else {
            File("app/src/main/assets")
        }
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun testAllScenariosWithHeuristics() {
        val mockAssetManager = mockk<AssetManager>()
        every { mockAssetManager.open("catalog.json") } answers {
            File(assetsDir, "catalog.json").inputStream()
        }
        every { mockAssetManager.open("rubrics/Rubrics_mini.json") } answers {
            File(assetsDir, "rubrics/Rubrics_mini.json").inputStream()
        }

        val catalogRepository = CatalogRepository(mockAssetManager)
        val rubricsLoader = RubricsLoader(mockAssetManager, catalogRepository)

        // Cargar las heurísticas desde Rubrics_mini.json
        val heuristics = rubricsLoader.loadHeuristics()
        println("=== Cargar Heurísticas ===")
        println("Heurísticas cargadas: ${heuristics.size}")
        heuristics.forEach { h ->
            println(" - Heurística: ${h.name} (ID: ${h.id})")
        }
        assertNotNull(heuristics)

        val catalogMap = catalogRepository.items.associateBy { it.id.lowercase() }

        // Localizar y listar los escenarios de prueba
        val scenariosDir = File(assetsDir, "test_escenarios")
        assertTrue("El directorio de escenarios de prueba debe existir", scenariosDir.exists())

        val scenarioFiles = scenariosDir.listFiles { _, name -> name.endsWith(".json") } ?: emptyArray()
        println("\n=== Procesando Escenarios en ${scenariosDir.absolutePath} ===")

        val jsonSerializer = Json { ignoreUnknownKeys = true }

        scenarioFiles.forEach { file ->
            println("\n--------------------------------------------------")
            println("Escenario: ${file.name}")
            println("--------------------------------------------------")
            
            val jsonContent = file.readText()
            val projectData = jsonSerializer.decodeFromString<ProjectData>(jsonContent)
            
            val scene = ProjectMapper.toScene(projectData, catalogMap)
            
            var totalIssues = 0
            var totalScore = 0.0
            heuristics.forEach { heuristic ->
                val issues = heuristic.calcular(scene)
                if (issues.isNotEmpty()) {
                    totalIssues += issues.size
                    totalScore += issues.sumOf { it.score.toDouble() }
                    println("Heurística [${heuristic.name}] (ID: ${heuristic.id}) detectó ${issues.size} problema(s):")
                    issues.forEach { issue ->
                        println("   * Categoría: ${issue.category}, Objeto: ${issue.sourceObjectId}, Puntuación: ${issue.score}")
                        println("     Alerta: ${issue.shortDescription}")
                        println("     Detalle ADA: ${issue.longDescription}")
                        println("     Sugerencias: ${issue.fixSuggestions.joinToString()}")
                    }
                }
            }
            
            println("Total de problemas detectados en ${file.name}: $totalIssues (Score Total: $totalScore)")

            val expectedScore = when {
                file.name.contains("baño", ignoreCase = true) || 
                file.name.contains("banio", ignoreCase = true) || 
                file.name.contains("ba%C3%B1o", ignoreCase = true) -> 30.0
                file.name.contains("dormitorio", ignoreCase = true) -> 25.0
                file.name.contains("cocina", ignoreCase = true) -> 40.0
                file.name.contains("integrado", ignoreCase = true) -> 85.0
                else -> -1.0
            }

            if (expectedScore >= 0.0) {
                assertEquals("El score total para el escenario ${file.name} no coincide", expectedScore, totalScore, 0.01)
            }
        }
    }
}