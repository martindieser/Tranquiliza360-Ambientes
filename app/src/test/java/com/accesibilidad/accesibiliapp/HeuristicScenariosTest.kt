package com.accesibilidad.accesibiliapp

import android.content.res.AssetManager
import android.util.Log
import com.accesibilidad.accesibiliapp.data.models.ProjectData
import com.accesibilidad.accesibiliapp.data.mappers.ProjectMapper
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
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.io.File

enum class HeuristicType(val idSnippet: String) {
    EXISTENCE("existence"),
    DIM_HEIGHT("dim_height"),
    POSITIONAL("positional"),
    RADIUS("radius")
}

data class ExpectedProblem(
    val objectId: String,
    val type: HeuristicType
)

data class DetectedProblem(
    val objectId: String?,
    val heuristicId: String
)

class HeuristicScenariosTest {

    private lateinit var assetsDir: File
    // P1: Altura de la cama
    // P2: Altura de la mesa
    // P3: Altura de la mesada
    // P4: Radio de la puerta

    // P6: Altura de la alacena
    // P7: Altura de la pileta del baño

    // P10: Altura interruptor de luz
    // P11: Altura toma eléctrica
    // P12: Barra apoyo adultos cerca de bañera

    // P14: Alarma incendios
    // P15: Barra cerca bañera
    // P16: Barra cerca inodoro
    // P17: Alfombra
    // P18: Tijeras
    // P19: Cuchillo
    // P20: Medicamentos


    private val expectedProblemsMap = mapOf(
        "baño.json" to listOf(
            ExpectedProblem("ijgewohz", HeuristicType.POSITIONAL),  // P7: Altura de la pileta del baño
            ExpectedProblem("yudorvwc", HeuristicType.POSITIONAL),  // P12: Barra apoyo adultos cerca de bañera
            ExpectedProblem("av6a3xuj", HeuristicType.EXISTENCE),   // P15: Barra cerca bañera
            ExpectedProblem("81l186o6", HeuristicType.EXISTENCE),   // P16: Barra cerca inodoro
            ExpectedProblem("jqvb0uta", HeuristicType.EXISTENCE),   // P17: Alfombra
        ),
        "dormitorio.json" to listOf(
            ExpectedProblem("b1tgz7wu", HeuristicType.DIM_HEIGHT),  // P1: Altura de la cama
            ExpectedProblem("aub7zl2c", HeuristicType.POSITIONAL),  // P10: Interruptor de luz
            ExpectedProblem("0fqxdfzv", HeuristicType.POSITIONAL),  // P11: Toma eléctrica
            ExpectedProblem("af0li9kr", HeuristicType.EXISTENCE),   // P17: Alfombra
        ),
        "cocina.json" to listOf(
            ExpectedProblem("mt5qt4vs", HeuristicType.DIM_HEIGHT),  // P2: Altura de la mesa
            ExpectedProblem("blnmgah9", HeuristicType.DIM_HEIGHT),  // P3: Altura de la mesada
            ExpectedProblem("suaege7a", HeuristicType.RADIUS),      // P4: Radio de la puerta
            ExpectedProblem("5rv2fnva", HeuristicType.POSITIONAL),  // P6: Altura de la alacena
            ExpectedProblem("scene", HeuristicType.EXISTENCE),      // P14: Alarma incendios
            ExpectedProblem("kqkebr03", HeuristicType.EXISTENCE),   // P18: Tijeras
            ExpectedProblem("f130k8ly", HeuristicType.EXISTENCE),   // P19: Cuchillo
            ExpectedProblem("p9wu2ey8", HeuristicType.EXISTENCE),   // P20: Medicamentos
        ),
        "integrado.json" to listOf( // Todos los anteriores combinados
            // Baño
            ExpectedProblem("bano_ijgewohz", HeuristicType.POSITIONAL), // P7: Altura de la pileta del baño
            ExpectedProblem("rgipikxn", HeuristicType.POSITIONAL),      // P12: Barra apoyo adultos cerca de bañera
            ExpectedProblem("bano_av6a3xuj", HeuristicType.EXISTENCE),  // P15: Barra cerca bañera
            ExpectedProblem("bano_81l186o6", HeuristicType.EXISTENCE),  // P16: Barra cerca inodoro
            ExpectedProblem("bano_jqvb0uta", HeuristicType.EXISTENCE),  // P17: Alfombra
            // Dormitorio
            ExpectedProblem("dorm_b1tgz7wu", HeuristicType.DIM_HEIGHT), // P1: Altura de la cama
            ExpectedProblem("dorm_aub7zl2c", HeuristicType.POSITIONAL), // P10: Interruptor de luz
            ExpectedProblem("dorm_0fqxdfzv", HeuristicType.POSITIONAL), // P11: Toma eléctrica
            ExpectedProblem("dorm_af0li9kr", HeuristicType.EXISTENCE),  // P17: Alfombra
            // Cocina
            ExpectedProblem("coc_mt5qt4vs", HeuristicType.DIM_HEIGHT),  // P2: Altura de la mesa
            ExpectedProblem("coc_blnmgah9", HeuristicType.DIM_HEIGHT),  // P3: Altura de la mesada
            ExpectedProblem("coc_suaege7a", HeuristicType.RADIUS),       // P4: Radio de la puerta
            ExpectedProblem("coc_5rv2fnva", HeuristicType.POSITIONAL),  // P6: Altura de la alacena
            ExpectedProblem("scene", HeuristicType.EXISTENCE),          // P14: Alarma incendios
            ExpectedProblem("coc_kqkebr03", HeuristicType.EXISTENCE),   // P18: Tijeras
            ExpectedProblem("coc_f130k8ly", HeuristicType.EXISTENCE),   // P19: Cuchillo
            ExpectedProblem("coc_p9wu2ey8", HeuristicType.EXISTENCE),   // P20: Medicamentos
        ),
        "limite_habitacion_l.json" to listOf(
            ExpectedProblem("door_entrance", HeuristicType.RADIUS),     // P4: Radio de la puerta
            ExpectedProblem("grabbar_l", HeuristicType.POSITIONAL),     // P12: Barra apoyo adultos cerca de bañera
            ExpectedProblem("carpet_l", HeuristicType.EXISTENCE),       // P17: Alfombra
        ),
        "limite_mueble_sobre_pared.json" to listOf(
            ExpectedProblem("bed_crossing_wall", HeuristicType.DIM_HEIGHT), // P1: Altura de la cama (centroide adentro x=160, atraviesa muro x=175)
            ExpectedProblem("carpet_bedroom", HeuristicType.EXISTENCE),     // P17: Alfombra (control interior)
            // Falso negativo intencional documentado para la tesis:
            // - table_outside_wall (P2: Mesa a 97.5 cm en x=185): Penetra 50 cm hacia adentro del dormitorio,
            //   pero al tener el centroide en x=185 (> 175), el ray-casting lo excluye de la habitación.
            ExpectedProblem("table_outside_wall", HeuristicType.DIM_HEIGHT),
        ),
        "limite_paredes_abiertas.json" to listOf(
            ExpectedProblem("carpet_cerrada", HeuristicType.EXISTENCE), // P17: Alfombra (zona con pared cerrada)
            // Falsos negativos intencionales por vano abierto (140 cm sin pared en eje Y):
            // - table_living (P2: Mesa a 97.5 cm en y=0): Ray-casting sale por el hueco (0 cruces), queda fuera de la habitación.
            // - carpet_abierta (P17: Alfombra en y=40): Ray-casting sale por el hueco (0 cruces), queda fuera de la habitación.
            ExpectedProblem("table_living", HeuristicType.DIM_HEIGHT),
            ExpectedProblem("carpet_abierta", HeuristicType.EXISTENCE),
        ),
        "limite_puerta_compartida.json" to listOf(
            ExpectedProblem("door_apertura", HeuristicType.RADIUS), // Caso 1: Detecta obstáculo del lado que abre
            ExpectedProblem("door_ambos", HeuristicType.RADIUS),    // Caso 2: Detecta obstáculo (por el lado que abre)
            // Caso 3 (door_opuesto): Falso negativo intencional para análisis de la tesis
            // (el obstáculo está en la habitación contigua y el motor no lo ve).
            ExpectedProblem("door_opuesto", HeuristicType.RADIUS),
        ),
        "umbral_adentro.json" to listOf(
            ExpectedProblem("g1cmlivo", HeuristicType.EXISTENCE),   // P18: Tijeras
            ExpectedProblem("y6r0mi04", HeuristicType.EXISTENCE),   // P19: Cuchillo
            ExpectedProblem("txdzcapx", HeuristicType.EXISTENCE),   // P20: Medicamentos
        ),
        "umbral_limite.json" to listOf(
            ExpectedProblem("g1cmlivo", HeuristicType.EXISTENCE),   // P18: Tijeras
            ExpectedProblem("y6r0mi04", HeuristicType.EXISTENCE),   // P19: Cuchillo
            ExpectedProblem("txdzcapx", HeuristicType.EXISTENCE),   // P20: Medicamentos
        ),
        "umbral_afuera.json" to listOf(
            //umbral mínimo
            ExpectedProblem("bed_afuera", HeuristicType.DIM_HEIGHT),    // P1: Altura de la cama
            ExpectedProblem("table_afuera", HeuristicType.DIM_HEIGHT),  // P2: Altura de la mesa
            ExpectedProblem("counter_afuera", HeuristicType.DIM_HEIGHT),// P3: Altura de la mesada
            ExpectedProblem("door_bva_afuera", HeuristicType.RADIUS),    // P4: Radio de la puerta
            ExpectedProblem("cabinet_afuera", HeuristicType.POSITIONAL),// P6: Altura de la alacena
            ExpectedProblem("sink_afuera", HeuristicType.POSITIONAL),   // P7: Altura de la pileta del baño

            ExpectedProblem("yvrx7wkn", HeuristicType.POSITIONAL),      // P10: Interruptor de luz, idk why u put two?
            ExpectedProblem("jl5twaxc", HeuristicType.POSITIONAL),      // P11: Toma eléctrica
            ExpectedProblem("z1p6h0zp", HeuristicType.POSITIONAL),      // P12: Barra apoyo adultos cerca de bañera

            ExpectedProblem("xqtyec8r", HeuristicType.EXISTENCE),       // P15: Barra cerca bañera
            ExpectedProblem("toilet_afuera", HeuristicType.EXISTENCE),  // P16: Barra cerca inodoro
            // P12 y P15 son el mismo caso, solo que en cada caso se prueba algo diferente,
            // en uno es el umbral de la posición de la grab bar, y en el otro es el umbral
            // para que se consideren próximos
            // Umbral mínimo
            ExpectedProblem("yyua9re5", HeuristicType.DIM_HEIGHT), // P1: Altura de la cama
            ExpectedProblem("606ufy8g", HeuristicType.DIM_HEIGHT), // P2: Altura de la mesa
            ExpectedProblem("ny3byew4", HeuristicType.DIM_HEIGHT), // P3: Altura de la mesada
            ExpectedProblem("lia03ooa", HeuristicType.POSITIONAL), // P10: Interruptor de luz, idk why u put two?
            ExpectedProblem("z5nzt63i", HeuristicType.POSITIONAL), // P11: Toma eléctrica
            ExpectedProblem("9jcfsn67", HeuristicType.POSITIONAL), // P12: Barra apoyo adultos cerca de bañera
        )
    )

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.v(any<String>(), any<String>()) } returns 0
        every { Log.d(any<String>(), any<String>()) } returns 0
        every { Log.i(any<String>(), any<String>()) } returns 0
        every { Log.w(any<String>(), any<String>()) } returns 0
        every { Log.e(any<String>(), any<String>()) } returns 0
        every { Log.e(any<String>(), any<String>(), any<Throwable>()) } returns 0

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
        val heuristics = rubricsLoader.loadHeuristics()
        assertNotNull(heuristics)

        val catalogMap = catalogRepository.items.associateBy { it.id.lowercase() }
        val scenariosDir = File(assetsDir, "test_escenarios")
        assertTrue("El directorio de escenarios de prueba debe existir", scenariosDir.exists())

        val scenarioFiles = scenariosDir.listFiles { _, name -> name.endsWith(".json") } ?: emptyArray()
        val jsonSerializer = Json { ignoreUnknownKeys = true }

        val allFailures = mutableListOf<String>()

        scenarioFiles.forEach { file ->
            val expectedList = expectedProblemsMap[file.name] ?: return@forEach

            val projectData = jsonSerializer.decodeFromString<ProjectData>(file.readText())
            val scene = ProjectMapper.toScene(projectData, catalogMap)

            val detectedIssues = heuristics.flatMap { heuristic ->
                heuristic.calcular(scene).map { issue ->
                    DetectedProblem(
                        objectId = issue.sourceObjectId,
                        heuristicId = heuristic.id
                    )
                }
            }

            val failure = checkScenarioProblems(file.name, detectedIssues, expectedList)
            if (failure != null) {
                allFailures.add(failure)
            } else {
                println("ESCENARIO OK: ${file.name} (Esperados: ${expectedList.size}, Detectados: ${detectedIssues.size} | TP: ${expectedList.size}, FN: 0, FP: 0)")
            }
        }

        if (allFailures.isNotEmpty()) {
            println("\n" + allFailures.joinToString("\n"))
            fail("Fallos en ${allFailures.size} escenario(s). Ver detalle arriba en el log.")
        }
    }

    private fun checkScenarioProblems(
        scenarioName: String,
        detectedIssues: List<DetectedProblem>,
        expectedList: List<ExpectedProblem>
    ): String? {
        val remainingDetected = detectedIssues.toMutableList()
        val falseNegatives = mutableListOf<ExpectedProblem>()
        val truePositives = mutableListOf<Pair<ExpectedProblem, DetectedProblem>>()

        for (expected in expectedList) {
            val matchIndex = remainingDetected.indexOfFirst { detected ->
                detected.objectId == expected.objectId &&
                    detected.heuristicId.contains(expected.type.idSnippet, ignoreCase = true)
            }

            if (matchIndex != -1) {
                val matched = remainingDetected.removeAt(matchIndex)
                truePositives.add(expected to matched)
            } else {
                falseNegatives.add(expected)
            }
        }

        val falsePositives = remainingDetected

        if (falseNegatives.isNotEmpty() || falsePositives.isNotEmpty()) {
            val sb = StringBuilder()
            sb.appendLine("\n========================================================")
            sb.appendLine("FALLO EN ESCENARIO: $scenarioName")
            sb.appendLine("========================================================")
            sb.appendLine("Esperados: ${expectedList.size} | Detectados: ${detectedIssues.size} | TP: ${truePositives.size} | FN: ${falseNegatives.size} | FP: ${falsePositives.size}")

            if (truePositives.isNotEmpty()) {
                sb.appendLine("\n[✓] TP - Verdaderos Positivos (${truePositives.size}):")
                truePositives.forEach { (expected, detected) ->
                    sb.appendLine("   * Objeto: '${expected.objectId}' [Regla: ${expected.type}] (Heurística: ${detected.heuristicId})")
                }
            }

            if (falseNegatives.isNotEmpty()) {
                sb.appendLine("\n[-] FN - Falsos Negativos (${falseNegatives.size}):")
                falseNegatives.forEach {
                    sb.appendLine("   * Objeto: '${it.objectId}' [Regla: ${it.type}]")
                }
            }

            if (falsePositives.isNotEmpty()) {
                sb.appendLine("\n[+] FP - Falsos Positivos (${falsePositives.size}):")
                falsePositives.forEach {
                    sb.appendLine("   * Objeto: '${it.objectId}' [Heurística: ${it.heuristicId}]")
                }
            }
            sb.appendLine("========================================================\n")
            return sb.toString()
        }
        return null
    }
}