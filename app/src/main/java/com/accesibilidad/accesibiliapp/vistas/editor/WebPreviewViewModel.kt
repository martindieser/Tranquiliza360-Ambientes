package com.accesibilidad.accesibiliapp.vistas.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity
import com.accesibilidad.accesibiliapp.data.model.BridgeConfig
import com.accesibilidad.accesibiliapp.data.model.CatalogManager
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import com.accesibilidad.accesibiliapp.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import javax.inject.Inject

@HiltViewModel
class WebPreviewViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val captureRepository: CaptureRepository,
    private val catalogManager: CatalogManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<WebPreviewUiState>(WebPreviewUiState.Loading)
    val uiState: StateFlow<WebPreviewUiState> = _uiState.asStateFlow()

    val catalogItems: StateFlow<List<com.accesibilidad.accesibiliapp.data.model.CatalogItem>> = captureRepository.recordedLabels.map { labels ->
        if (labels.isEmpty()) catalogManager.items
        else catalogManager.items.filter { it.yoloLabel in labels }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), catalogManager.items)

    fun loadProject(projectId: Long?) {
        viewModelScope.launch {
            try {
                if (projectId == null || projectId == -1L) {
                    _uiState.value = WebPreviewUiState.Success(null)
                } else {
                    projectRepository.getProjectById(projectId).collect { project ->
                        _uiState.value = WebPreviewUiState.Success(project)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = WebPreviewUiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    suspend fun saveProject(json: String): Long? {
        captureRepository.setCurrentProjectJson(json)
        val currentCategoryId = captureRepository.categoryId.value
        return projectRepository.saveProjectFromJson(json, currentCategoryId)
    }

    fun getInitialProjectJson(): String = captureRepository.currentProjectJson.value ?: "{}"

    fun getBridgeConfigJson(): String {
        val recordedLabels = captureRepository.recordedLabels.value
        val config = BridgeConfig(
            viewMode = "2d",
            readOnly = false,
            integrationMode = true,
            catalog = catalogManager.getBridgeCatalog(recordedLabels)
        )
        return Json.encodeToString(config)
    }
}

sealed class WebPreviewUiState {
    object Loading : WebPreviewUiState()
    data class Success(val project: ProjectEntity?) : WebPreviewUiState()
    data class Error(val message: String) : WebPreviewUiState()
}
