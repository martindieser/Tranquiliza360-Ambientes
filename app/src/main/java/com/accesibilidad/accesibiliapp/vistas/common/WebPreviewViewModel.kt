package com.accesibilidad.accesibiliapp.vistas.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity
import com.accesibilidad.accesibiliapp.data.repository.CaptureRepository
import com.accesibilidad.accesibiliapp.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

@Serializable
data class BridgeConfig(
    val viewMode: String = "2d",
    val readOnly: Boolean = false,
    val integrationMode: Boolean = false
)

@HiltViewModel
class WebPreviewViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val captureRepository: CaptureRepository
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

    fun saveProject(json: String) {
        viewModelScope.launch {
            val currentCategoryId = captureRepository.categoryId.value
            projectRepository.saveProjectFromJson(json, currentCategoryId)
            // Aquí podrías actualizar el estado para mostrar un "Guardado exitoso" momentáneo
        }
    }

    fun getInitialProjectJson(): String {
        // TODO: Implementar la solución completa a futuro para decidir qué proyecto cargar
        // basado en la interacción previa del usuario. Por ahora devolvemos un JSON vacío.
        return Json.encodeToString(emptyMap<String, String>())
    }

    fun getBridgeConfigJson(): String {
        // TODO: Implementar lógica dinámica a futuro. Por ahora hardcodeamonopis la config.
        val config = BridgeConfig(integrationMode = true, readOnly=false)
        return Json.encodeToString(config)
    }
}

sealed class WebPreviewUiState {
    object Loading : WebPreviewUiState()
    data class Success(val project: ProjectEntity?) : WebPreviewUiState()
    data class Error(val message: String) : WebPreviewUiState()
}
