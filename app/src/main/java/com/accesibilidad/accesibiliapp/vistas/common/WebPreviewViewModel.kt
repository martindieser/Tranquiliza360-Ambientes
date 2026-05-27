package com.accesibilidad.accesibiliapp.vistas.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity
import com.accesibilidad.accesibiliapp.data.model.BridgeConfig
import com.accesibilidad.accesibiliapp.data.model.CatalogManager
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import com.accesibilidad.accesibiliapp.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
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

    fun loadProject(projectId: Long?) {
        viewModelScope.launch {
            if (projectId == null || projectId == -1L) {
                // Nuevo proyecto (vacío o con default JSON si se prefiere)
                _uiState.value = WebPreviewUiState.Success(null)
            } else {
                projectRepository.getProjectById(projectId).collect { project ->
                    _uiState.value = WebPreviewUiState.Success(project)
                }
            }
        }
    }

    suspend fun saveProject(json: String): Long? {
        val currentCategoryId = captureRepository.categoryId.value
        return projectRepository.saveProjectFromJson(json, currentCategoryId)
    }

    fun getInitialProjectJson(): String {
        // Dejado vacío por ahora como se solicitó
        return "{}"
    }

    fun getBridgeConfigJson(viewMode: String = "2d", readOnly: Boolean = false): String {
        val config = BridgeConfig(
            viewMode = viewMode,
            readOnly = readOnly,
            integrationMode = true,
            catalog = catalogManager.getBridgeCatalog()
        )
        return Json.encodeToString(config)
    }
}

sealed class WebPreviewUiState {
    object Loading : WebPreviewUiState()
    data class Success(val project: ProjectEntity?) : WebPreviewUiState()
    data class Error(val message: String) : WebPreviewUiState()
}
