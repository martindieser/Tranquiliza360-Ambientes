package com.accesibilidad.accesibiliapp.vistas.review

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import com.accesibilidad.accesibiliapp.data.entity.graph.GraphIssue
import com.accesibilidad.accesibiliapp.data.deteccion.DetectionResult
import com.accesibilidad.accesibiliapp.data.entity.IssueWithBarriers
import com.accesibilidad.accesibiliapp.data.entity.ReportEntity
import com.accesibilidad.accesibiliapp.data.entity.ReportMetadata
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import com.accesibilidad.accesibiliapp.data.repository.HeuristicRepository
import com.accesibilidad.accesibiliapp.data.repository.ReportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject

@HiltViewModel
class HeuristicReviewViewModel @Inject constructor(
    private val captureRepository: CaptureRepository,
    private val heuristicsRepository: HeuristicRepository,
    private val reportRepository: ReportRepository,
) : ViewModel() {

    // 1. Detección cruda (tiene los BoundingBoxes y el Bitmap)
    val detectionResult: StateFlow<DetectionResult?> = captureRepository.detectionResult
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // 2. Issues descartados manualmente por el usuario
    // MODIFICADO: Usamos GraphIssue para mantener consistencia con allIssues y evitar errores de tipos
    private val _dismissedIssues = MutableStateFlow<Set<GraphIssue>>(emptySet())
    val dismissedIssues = _dismissedIssues.asStateFlow()

    // 3. LOGICA CENTRAL: Cálculo de Issues
    // Combinamos el resultado de la detección con la lista de heurísticas disponibles en la BD.
    // NOTA: Se comenta temporalmente la lógica de YOLO para favorecer el flujo de Grafos.
    val allIssues: StateFlow<Map<String, List<GraphIssue>>> = combine(
        detectionResult,
        heuristicsRepository.getAll() //
    ) { result, heuristicsList ->
        emptyMap<String, List<GraphIssue>>()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // 4. Filtrado para la UI (Issues totales MENOS los descartados)
    val issues: StateFlow<Map<String, List<GraphIssue>>> = combine(allIssues, dismissedIssues) { all, dismissed ->
        all.mapValues { (_, heuristicIssues) ->
            heuristicIssues.filter { !dismissed.contains(it) }
        }.filterValues { it.isNotEmpty() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // 5. Estado de heurísticas descartadas (cuando se descartaron todos sus issues)
    val dismissedHeuristics: StateFlow<Set<String>> = combine(allIssues, dismissedIssues) { all, dismissed ->
        all.filter { (_, heuristicIssues) ->
            heuristicIssues.isNotEmpty() && heuristicIssues.all { dismissed.contains(it) }
        }.keys
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // --- Acciones de la UI ---

    fun dismissHeuristic(heuristicName: String) {
        val issuesToDismiss = allIssues.value[heuristicName] ?: return
        _dismissedIssues.update { current -> current + issuesToDismiss }
    }

    fun restoreHeuristic(heuristicName: String) {
        val issuesToRestore = allIssues.value[heuristicName] ?: return
        _dismissedIssues.update { current -> current - issuesToRestore.toSet() }
    }

    fun getImage(): Bitmap? {
       return captureRepository.detectionResult.value?.bitmap
    }


    suspend fun generateReport(reportName: String): Long? {
        val currentCategoryId = captureRepository.categoryId.value
        val currentBitmap = captureRepository.detectionResult.value?.bitmap
        // MODIFICADO: Mapeo temporal para que compile (aunque este flujo no se use)
        val activeIssues = emptyList<IssueWithBarriers>()

        return withContext(Dispatchers.IO) {
            try {
                // CAMBIO: Convertimos el bitmap de memoria a bytes
                // Si currentBitmap es null (raro en este punto), guardamos un array vacío
                val imageBytes = bitmapToByteArray(currentBitmap)

                val metadata = ReportMetadata(
                    name = reportName,
                    image = imageBytes,
                    categoryId = currentCategoryId
                )

                val reportEntity = ReportEntity(
                    metadata = metadata,
                    issues = activeIssues
                )

                reportRepository.insertReport(reportEntity)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    private fun bitmapToByteArray(bitmap: Bitmap?): ByteArray {
        if (bitmap == null) return ByteArray(0)

        val stream = ByteArrayOutputStream()
        // Compresión JPEG calidad 90 (buen balance calidad/espacio)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
        return stream.toByteArray()
    }

    override fun onCleared() {
        captureRepository.resetToOriginal()
        super.onCleared()
    }
}